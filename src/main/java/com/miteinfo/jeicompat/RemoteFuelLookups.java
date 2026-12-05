package com.miteinfo.jeicompat;

import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.LootPredicates;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class RemoteFuelLookups {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.PREDICATE, context -> context.register(
                    LootPredicates.FAST_FURNACE,
                    MatchBlock.blockMatches(BlockPredicate.Builder.block().of(
                            context.lookup(Registries.BLOCK), Blocks.SMOKER, Blocks.BLAST_FURNACE)).build()))
            .add(Registries.CONTEXT_INT_PROVIDER, ContextIntProviders::bootstrap);

    private RemoteFuelLookups() {}

    public static HolderLookup.Provider builtIns() {
        return BuiltInFuelLookup.INSTANCE;
    }

    // Remote clients do not receive the server's reloadable fuel providers.
    private static final class BuiltInFuelLookup {
        private static final HolderLookup.Provider INSTANCE = BUILDER.build(
                RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }
}
