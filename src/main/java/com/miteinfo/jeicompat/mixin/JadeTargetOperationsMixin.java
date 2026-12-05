package com.miteinfo.jeicompat.mixin;

import com.miteinfo.jeicompat.MissingRegistryReferences;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Jade 26.3.5 reload: filter only the optional IgnoreList.values iteration. */
@Pseudo
@Mixin(targets = "snownee.jade.impl.config.TargetOperationRepositoryImpl", remap = false)
public abstract class JadeTargetOperationsMixin<T> {
    @Shadow @Final private ResourceKey<? extends Registry<T>> registry;

    @Redirect(method = "reload", at = @At(value = "INVOKE",
            target = "Ljava/util/List;iterator()Ljava/util/Iterator;", ordinal = 0),
            require = 1, allow = 1, remap = false)
    private Iterator<String> mite$skipRemovedOptionalTargets(List<String> values, HolderLookup.Provider provider) {
        return MissingRegistryReferences.filterOptionalIds(values, this.registry, provider).iterator();
    }
}
