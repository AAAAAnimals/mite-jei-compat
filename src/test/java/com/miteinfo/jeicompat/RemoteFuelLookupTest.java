package com.miteinfo.jeicompat;

import java.lang.reflect.Constructor;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootPredicates;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.level.storage.loot.LootParams;

public final class RemoteFuelLookupTest {
    public static void main(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        var stdout = System.out;
        var stderr = System.err;
        try {
            Bootstrap.bootStrap();
        } finally {
            System.setOut(stdout);
            System.setErr(stderr);
        }
        HolderLookup.Provider lookups = RemoteFuelLookups.builtIns();
        if (lookups.lookupOrThrow(Registries.CONTEXT_INT_PROVIDER)
                .get(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS).isEmpty()) {
            throw new AssertionError("Missing built-in wood fuel time provider");
        }
        if (lookups.lookupOrThrow(Registries.PREDICATE)
                .get(LootPredicates.FAST_FURNACE).isEmpty()) {
            throw new AssertionError("Missing fast-furnace loot predicate");
        }
        if (lookups.lookup(Registries.LOOT_TABLE).isPresent()
                || lookups.lookup(Registries.STRUCTURE).isPresent()) {
            throw new AssertionError("Remote fuel lookup must not bootstrap loot tables or structures");
        }

        int furnace = fuelTicks(lookups, Blocks.FURNACE.defaultBlockState());
        int blastFurnace = fuelTicks(lookups, Blocks.BLAST_FURNACE.defaultBlockState());
        int smoker = fuelTicks(lookups, Blocks.SMOKER.defaultBlockState());
        if (furnace != 300 || blastFurnace != 150 || smoker != 150) {
            throw new AssertionError("Unexpected oak-log fuel ticks: "
                    + furnace + ", " + blastFurnace + ", " + smoker);
        }
        System.out.println("REMOTE_FUEL_LOOKUPS PASS furnace=300 blast=150 smoker=150");
    }

    private static int fuelTicks(HolderLookup.Provider lookups,
                                 net.minecraft.world.level.block.state.BlockState furnaceState) throws Exception {
        ContextMap parameters = ContextMap.builder().set(LootContextParams.BLOCK_STATE, furnaceState).build();
        LootParams lootParams = new LootParams(null, parameters, Map.of(), 0.0f);
        Constructor<LootContext> constructor = LootContext.class.getDeclaredConstructor(
                LootParams.class, RandomSource.class, net.minecraft.core.HolderGetter.Provider.class);
        constructor.setAccessible(true);
        LootContext context = constructor.newInstance(lootParams, RandomSource.create(), lookups);
        return new ResolvableInt.Reference(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .get(context, 0);
    }
}
