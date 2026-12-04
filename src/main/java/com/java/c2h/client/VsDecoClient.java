package com.java.c2h.client;

import com.java.c2h.VsDecoMod;
import com.java.c2h.init.VsDecoModBlockEntities;
import com.java.c2h.init.VsDecoModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VsDecoMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VsDecoClient {
    private VsDecoClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(VsDecoModMenus.CONVERSION_TABLE.get(), ConversionTableScreen::new);
            BlockEntityRenderers.register(VsDecoModBlockEntities.CONVERSION_TABLE.get(), ConversionTableRenderer::new);
        });
    }
}
