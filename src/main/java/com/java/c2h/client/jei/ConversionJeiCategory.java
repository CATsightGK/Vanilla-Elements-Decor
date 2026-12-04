package com.java.c2h.client.jei;

import com.java.c2h.ConversionLogic.Recipe;
import com.java.c2h.VsDecoMod;
import com.java.c2h.client.ConversionTableScreen;
import com.java.c2h.init.VsDecoModBlocks;
import com.java.c2h.menu.ConversionTableMenu;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class ConversionJeiCategory implements IRecipeCategory<Recipe> {
    public static final RecipeType<Recipe> TYPE =
            new RecipeType<>(new ResourceLocation(VsDecoMod.MODID, "conversion_table"), Recipe.class);
    private final IDrawable background;
    private final IDrawable icon;

    public ConversionJeiCategory(IGuiHelper helper) {
        background = helper.drawableBuilder(ConversionTableScreen.TEXTURE, 0, 0,
                        ConversionTableScreen.WIDTH, ConversionTableScreen.TOP_PANEL_HEIGHT)
                .setTextureSize(ConversionTableScreen.WIDTH, ConversionTableScreen.HEIGHT).build();
        icon = helper.createDrawableItemStack(new ItemStack(VsDecoModBlocks.CONVERSION_TABLE.get()));
    }

    @Override public RecipeType<Recipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("block.vs_deco.conversion_table"); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, ConversionTableMenu.BLUEPRINT_X, ConversionTableMenu.BLUEPRINT_Y)
                .addItemStack(recipe.blueprintStack());
        builder.addSlot(RecipeIngredientRole.INPUT, ConversionTableMenu.INPUT_X, ConversionTableMenu.MATERIAL_Y)
                .addIngredients(recipe.input());
        var output = builder.addSlot(RecipeIngredientRole.OUTPUT, ConversionTableMenu.OUTPUT_X, ConversionTableMenu.MATERIAL_Y)
                .addItemStack(recipe.result(ItemStack.EMPTY));
        if (recipe.restoresPreviousPlanks()) {
            output.addTooltipCallback((slot, tooltip) ->
                    tooltip.add(Component.translatable("jei.vs_deco.conversion_table.beehive_reverse")));
        }
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        int frame = (int) ((System.currentTimeMillis() / 100L) % 46L);
        ConversionTableScreen.drawArrow(graphics, 0, 0, frame);
    }
}
