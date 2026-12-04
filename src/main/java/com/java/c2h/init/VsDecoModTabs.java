/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.java.c2h.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import com.java.c2h.VsDecoMod;
import com.java.c2h.block.VanillaWood;

public class VsDecoModTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VsDecoMod.MODID);
    public static final RegistryObject<CreativeModeTab> VS_DECO = REGISTRY.register("vs_deco",
            () -> CreativeModeTab.builder().title(Component.translatable("item_group.vs_deco.vs_deco"))
                    .icon(() -> new ItemStack(VsDecoModBlocks.CONVERSION_TABLE.get()))
                    .displayItems((parameters, tabData) -> {
                        tabData.accept(VsDecoModBlocks.PAINTED_BRICK_WHITE.get().asItem());
                        tabData.accept(VsDecoModBlocks.SLAB_PAINTED_BRICK_WHITE.get().asItem());
                        tabData.accept(VsDecoModBlocks.STAIRS_PAINTED_BRICK_WHITE.get().asItem());
                        tabData.accept(VsDecoModBlocks.STYLE_WOOD_BLOCK.get().asItem());
                        for (VanillaWood wood : VanillaWood.NON_OAK) {
                            tabData.accept(VsDecoModBlocks.beehivePlanks(wood).get().asItem());
                        }
                        for (VanillaWood wood : VanillaWood.values()) {
                            tabData.accept(VsDecoModBlocks.bookshelfPlanks(wood).get().asItem());
                        }
                        tabData.accept(VsDecoModBlocks.STYLE_WOOD_HAND_RAIL.get().asItem());
                        tabData.accept(VsDecoModBlocks.CONVERSION_TABLE.get().asItem());
                        tabData.accept(VsDecoModItems.BEEHIVE_WOOD_BLUEPRINT.get());
                        tabData.accept(VsDecoModItems.LECTERN_RAILING_BLUEPRINT.get());
                        tabData.accept(VsDecoModItems.CHISELED_BOOKSHELF_BLUEPRINT.get());
                    }).build());
}
