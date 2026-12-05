package com.miteinfo.jeicompat;

import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** Cross-registry and malformed-config cases must retain the consumer's diagnostics. */
public final class MissingRegistryReferencesTest {
    public static void main(String[] args) {
        ResourceKey<Registry<String>> entityKey = ResourceKey.createRegistryKey(id("entity_type"));
        ResourceKey<Registry<String>> blockKey = ResourceKey.createRegistryKey(id("block"));
        var entities = new MappedRegistry<String>(entityKey, Lifecycle.stable());
        var blocks = new MappedRegistry<String>(blockKey, Lifecycle.stable());
        Registry.register(entities, id("pig"), "pig");
        // A catalog entry which exists in the current registry must never be skipped.
        Registry.register(blocks, id("acacia_button"), "present block");
        entities.freeze();
        blocks.freeze();
        HolderLookup.Provider provider = HolderLookup.Provider.create(Stream.of(entities, blocks));

        List<String> input = new ArrayList<>(List.of("pig", "interaction", "minecraft:text_display",
                "acacia_button", "minecraft:a_typo", "othermod:interaction", "BAD ID", "/minecraft:.*/"));
        List<String> snapshot = List.copyOf(input);
        List<String> filtered = MissingRegistryReferences.filterOptionalIds(input, entityKey, provider);
        require(filtered.equals(List.of("pig", "acacia_button", "minecraft:a_typo",
                "othermod:interaction", "BAD ID", "/minecraft:.*/")), "skip only known removed entities");
        require(input.equals(snapshot), "original config values must not be changed");
        List<String> blockValues = List.of("acacia_button", "interaction", "stone", "barrier");
        require(MissingRegistryReferences.filterOptionalIds(blockValues, blockKey, provider) == blockValues,
                "present entries, wrong registry, unknown and retained vanilla IDs must survive");
        require(MissingRegistryReferences.find(provider, entityKey, id("pig")).orElseThrow().value().equals("pig"),
                "live lookup must preserve existing identity");
        require(MissingRegistryReferences.find(provider, entityKey, id("interaction")).isEmpty(),
                "must not manufacture removed holders or fallback entries");
        require(entities.size() == 1 && blocks.size() == 1, "registry sizes must remain unchanged");
        require(MissingRegistryReferences.filterOptionalIds(List.of("acacia_door"), blockKey, provider).isEmpty(),
                "future block adapters use the same registry-aware catalog");
        ResourceKey<Registry<String>> unknown = ResourceKey.createRegistryKey(id("unknown_registry"));
        try {
            MissingRegistryReferences.filterOptionalIds(List.of("interaction"), unknown, provider);
            throw new AssertionError("missing required registry must still fail");
        } catch (IllegalStateException expected) {
            // The caller's required registry contract remains strict.
        }
        System.out.println("MISSING_REGISTRY_REFERENCES PASS known-removal/wrong-registry/typo/regex/config/identity/no-registration");
    }

    private static Identifier id(String path) { return Identifier.parse(path); }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
