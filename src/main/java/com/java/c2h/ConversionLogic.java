package com.java.c2h;

import com.java.c2h.block.VanillaWood;
import com.java.c2h.init.VsDecoModBlocks;
import com.java.c2h.init.VsDecoModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.DifferenceIngredient;

import java.util.ArrayList;
import java.util.List;

public final class ConversionLogic {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int BLUEPRINT_SLOT = 2;
    public static final int SLOT_COUNT = 3;

    private ConversionLogic() {
    }

    public static boolean isBlueprint(ItemStack stack) {
        return stack.is(VsDecoModItems.BEEHIVE_WOOD_BLUEPRINT.get())
                || stack.is(VsDecoModItems.LECTERN_RAILING_BLUEPRINT.get())
                || stack.is(VsDecoModItems.CHISELED_BOOKSHELF_BLUEPRINT.get());
    }

    public static boolean isConvertible(ItemStack stack) {
        for (Recipe recipe : recipes()) {
            if (recipe.input().test(stack)) {
                return true;
            }
        }
        return false;
    }

    public static Recipe findRecipe(ItemStack input, ItemStack blueprint) {
        if (!input.isEmpty() && !blueprint.isEmpty()) {
            for (Recipe recipe : recipes()) {
                if (blueprint.is(recipe.blueprint()) && recipe.input().test(input)) {
                    return recipe;
                }
            }
        }
        return null;
    }

    public static List<Recipe> recipes() {
        return Recipes.ALL;
    }

    public record Recipe(Item blueprint, Ingredient input, Item output, int ticks) {
        public ItemStack blueprintStack() {
            return new ItemStack(blueprint);
        }

        public boolean remembersPlanks() {
            return this == Recipes.DEFAULT_FORWARD;
        }

        public boolean restoresPreviousPlanks() {
            return this == Recipes.DEFAULT_REVERSE;
        }

        public ItemStack result(ItemStack previousPlanks) {
            if (restoresPreviousPlanks() && previousPlanks.is(ItemTags.PLANKS)) {
                return previousPlanks.copyWithCount(1);
            }
            return new ItemStack(output);
        }
    }

    private static final class Recipes {
        private static final Item BEEHIVE_BLUEPRINT = VsDecoModItems.BEEHIVE_WOOD_BLUEPRINT.get();
        private static final Item DEFAULT_BEEHIVE = VsDecoModItems.STYLE_WOOD_BLOCK.get();
        private static final Recipe DEFAULT_FORWARD = new Recipe(BEEHIVE_BLUEPRINT, defaultPlankInput(), DEFAULT_BEEHIVE, 10);
        private static final Recipe DEFAULT_REVERSE = new Recipe(BEEHIVE_BLUEPRINT, Ingredient.of(DEFAULT_BEEHIVE), Items.OAK_PLANKS, 20);
        private static final List<Recipe> ALL = createRecipes();

        private static Ingredient defaultPlankInput() {
            Item[] variantPlanks = VanillaWood.NON_OAK.stream().map(VanillaWood::plankItem).toArray(Item[]::new);
            return CompoundIngredient.of(Ingredient.of(Items.OAK_PLANKS),
                    DifferenceIngredient.of(Ingredient.of(ItemTags.PLANKS), Ingredient.of(variantPlanks)));
        }

        private static List<Recipe> createRecipes() {
            List<Recipe> recipes = new ArrayList<>();
            recipes.add(DEFAULT_REVERSE);
            for (VanillaWood wood : VanillaWood.NON_OAK) {
                Item beehive = VsDecoModBlocks.beehivePlanks(wood).get().asItem();
                addPair(recipes, BEEHIVE_BLUEPRINT, wood.plankItem(), beehive);
            }
            recipes.add(DEFAULT_FORWARD);
            addPair(recipes, VsDecoModItems.LECTERN_RAILING_BLUEPRINT.get(), Items.OAK_PLANKS,
                    VsDecoModItems.STYLE_WOOD_HAND_RAIL.get());
            Item bookshelfBlueprint = VsDecoModItems.CHISELED_BOOKSHELF_BLUEPRINT.get();
            for (VanillaWood wood : VanillaWood.values()) {
                addPair(recipes, bookshelfBlueprint, wood.plankItem(), VsDecoModBlocks.bookshelfPlanks(wood).get().asItem());
            }
            return List.copyOf(recipes);
        }

        private static void addPair(List<Recipe> recipes, Item blueprint, Item plank, Item decorated) {
            recipes.add(new Recipe(blueprint, Ingredient.of(plank), decorated, 10));
            recipes.add(new Recipe(blueprint, Ingredient.of(decorated), plank, 20));
        }
    }
}

