package com.java.c2h.client.jei;

import com.java.c2h.ConversionLogic;
import com.java.c2h.VsDecoMod;
import com.java.c2h.init.VsDecoModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class ConversionJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(VsDecoMod.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ConversionJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(ConversionJeiCategory.TYPE, ConversionLogic.recipes());
        registration.addItemStackInfo(new ItemStack(VsDecoModBlocks.CONVERSION_TABLE.get()),
                net.minecraft.network.chat.Component.translatable("block.vs_deco.conversion_table"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(VsDecoModBlocks.CONVERSION_TABLE.get()), ConversionJeiCategory.TYPE);
    }
}
