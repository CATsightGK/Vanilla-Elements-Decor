package com.java.c2h.init;

import com.java.c2h.VsDecoMod;
import com.java.c2h.menu.ConversionTableMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class VsDecoModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, VsDecoMod.MODID);
    public static final RegistryObject<MenuType<ConversionTableMenu>> CONVERSION_TABLE =
            REGISTRY.register("conversion_table", () -> IForgeMenuType.create(ConversionTableMenu::new));

    private VsDecoModMenus() {
    }
}
