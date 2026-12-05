package com.miteinfo.jeicompat.mixin;

import com.miteinfo.jeicompat.RemoteFuelLookups;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "mezz.jei.fabric.platform.ItemStackHelper", remap = false)
public abstract class FuelRegistryMixin {
    @Redirect(
            method = "createFuelContext",
            at = @At(
                    value = "INVOKE",
                    target = "Lmezz/jei/common/util/RegistryUtil;getRegistryProvider()Lnet/minecraft/core/HolderLookup$Provider;",
                    remap = false),
            require = 1,
            allow = 1,
            remap = false)
    private static HolderLookup.Provider mite$useLiveFuelRegistries() {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            return server.reloadableRegistries().lookup();
        }

        return RemoteFuelLookups.builtIns();
    }
}
