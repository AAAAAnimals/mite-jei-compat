package com.miteinfo.jeicompat;

import com.mite.content.MiteContentRemoval;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Optional-reference adapters for third-party mods. This class never registers content,
 * changes Registry.get semantics, or supplies air/fake holders for missing entries.
 * Mandatory dependencies must still fail in the calling mod.
 */
public final class MissingRegistryReferences {
    private static final Logger LOGGER = LoggerFactory.getLogger("MITE Registry Compat");
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private MissingRegistryReferences() {}

    /** Resolve against the caller's actual registries; a missing entry remains empty. */
    public static <T> Optional<Holder.Reference<T>> find(HolderLookup.Provider provider,
            ResourceKey<? extends Registry<T>> registry, Identifier id) {
        return provider.lookupOrThrow(registry).get(ResourceKey.create(registry, id));
    }

    /**
     * Skip only valid literal IDs in MITE's removal catalog which are absent in this
     * exact registry. Preserve regexes, typos, unknown mods and existing entries so
     * the consumer retains its normal validation. Do not mutate persisted config.
     */
    public static <T> List<String> filterOptionalIds(List<String> entries,
            ResourceKey<? extends Registry<T>> registry, HolderLookup.Provider provider) {
        var lookup = provider.lookupOrThrow(registry);
        return filterOptionalIds(entries, registry.identifier(),
                id -> lookup.get(ResourceKey.create(registry, id)).isPresent());
    }

    static List<String> filterOptionalIds(List<String> entries, Identifier registry,
            Predicate<Identifier> exists) {
        List<String> filtered = null;
        for (int index = 0; index < entries.size(); index++) {
            String entry = entries.get(index);
            Identifier id = entry == null ? null : Identifier.tryParse(entry);
            boolean skip = id != null
                    && Catalog.BY_REGISTRY.getOrDefault(registry.toString(), Set.of()).contains(id)
                    && !exists.test(id);
            if (skip) {
                if (filtered == null) filtered = new ArrayList<>(entries.subList(0, index));
                if (REPORTED.add(registry + "/" + id)) {
                    LOGGER.info("[MITE Compat] Skipped optional reference {} in {}: removed by MITE",
                            id, registry);
                }
            } else if (filtered != null) {
                filtered.add(entry);
            }
        }
        return filtered == null ? entries : filtered;
    }

    private static final class Catalog {
        static final Map<String, Set<Identifier>> BY_REGISTRY = load();

        private static Map<String, Set<Identifier>> load() {
            Map<String, Set<Identifier>> catalog = new HashMap<>();
            Set<Identifier> blocks = read("remove_blocks.txt");
            catalog.put("minecraft:block", blocks);
            Set<Identifier> items = new HashSet<>(blocks);
            items.addAll(read("remove_items.txt"));
            Set<Identifier> entities = read("remove_entities.txt");
            for (Identifier entity : entities) {
                items.add(Identifier.fromNamespaceAndPath(entity.getNamespace(), entity.getPath() + "_spawn_egg"));
            }
            catalog.put("minecraft:item", Set.copyOf(items));
            catalog.put("minecraft:entity_type", entities);
            catalog.put("minecraft:worldgen/biome", read("remove_biomes.txt"));
            catalog.put("minecraft:enchantment", read("remove_enchantments.txt"));
            return Map.copyOf(catalog);
        }

        private static Set<Identifier> read(String name) {
            // Read the installed core's rules, not a copied list which can become stale.
            var stream = MiteContentRemoval.class.getResourceAsStream("/mite/" + name);
            if (stream == null) throw new IllegalStateException("Missing MITE removal catalog: " + name);
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                Set<Identifier> values = new HashSet<>();
                for (String line; (line = reader.readLine()) != null;) {
                    String value = line.replace("\uFEFF", "").trim();
                    if (!value.isEmpty() && !value.startsWith("#")) values.add(Identifier.parse(value));
                }
                return Set.copyOf(values);
            } catch (IOException error) {
                throw new IllegalStateException("Cannot read MITE removal catalog: " + name, error);
            }
        }
    }
}
