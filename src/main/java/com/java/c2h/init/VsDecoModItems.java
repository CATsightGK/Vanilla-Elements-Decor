/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.java.c2h.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraftforge.common.ForgeHooks;

import com.java.c2h.VsDecoMod;
import com.java.c2h.block.VanillaWood;

import java.util.List;

public class VsDecoModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, VsDecoMod.MODID);
	public static final RegistryObject<Item> PAINTED_BRICK_WHITE;
	public static final RegistryObject<Item> SLAB_PAINTED_BRICK_WHITE;
	public static final RegistryObject<Item> STAIRS_PAINTED_BRICK_WHITE;
	public static final RegistryObject<Item> STYLE_WOOD_BLOCK;
	public static final RegistryObject<Item> STYLE_WOOD_HAND_RAIL;
	public static final RegistryObject<Item> CONVERSION_TABLE;
	public static final RegistryObject<Item> CONVERSION_PAPER_DEBUG;
	public static final RegistryObject<Item> BEEHIVE_WOOD_BLUEPRINT;
	public static final RegistryObject<Item> LECTERN_RAILING_BLUEPRINT;
	public static final RegistryObject<Item> CHISELED_BOOKSHELF_BLUEPRINT;
	static {
		PAINTED_BRICK_WHITE = block(VsDecoModBlocks.PAINTED_BRICK_WHITE);
		SLAB_PAINTED_BRICK_WHITE = block(VsDecoModBlocks.SLAB_PAINTED_BRICK_WHITE);
		STAIRS_PAINTED_BRICK_WHITE = block(VsDecoModBlocks.STAIRS_PAINTED_BRICK_WHITE);
		STYLE_WOOD_BLOCK = block(VsDecoModBlocks.STYLE_WOOD_BLOCK);
		STYLE_WOOD_HAND_RAIL = block(VsDecoModBlocks.STYLE_WOOD_HAND_RAIL);
		CONVERSION_TABLE = block(VsDecoModBlocks.CONVERSION_TABLE);
		CONVERSION_PAPER_DEBUG = REGISTRY.register("conversion_paper_debug", () -> new Item(new Item.Properties()));
		BEEHIVE_WOOD_BLUEPRINT = blueprint("beehive_wood_blueprint");
		LECTERN_RAILING_BLUEPRINT = blueprint("lectern_railing_blueprint");
		for (VanillaWood wood : VanillaWood.NON_OAK) {
			block(VsDecoModBlocks.beehivePlanks(wood));
		}
		CHISELED_BOOKSHELF_BLUEPRINT = blueprint("chiseled_bookshelf_blueprint");
		for (VanillaWood wood : VanillaWood.values()) {
			RegistryObject<Block> bookshelf = VsDecoModBlocks.bookshelfPlanks(wood);
			REGISTRY.register(bookshelf.getId().getPath(), () -> new BlockItem(bookshelf.get(), new Item.Properties()) {
				@Override
				public int getBurnTime(ItemStack stack, RecipeType<?> recipeType) {
					return ForgeHooks.getBurnTime(new ItemStack(wood.plankItem()), recipeType);
				}
			});
		}
	}

	// Start of user code block custom items
	// End of user code block custom items
	private static RegistryObject<Item> blueprint(String id) {
		return REGISTRY.register(id, () -> new Item(new Item.Properties()) {
			@Override
			public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
				tooltip.add(Component.translatable("item.vs_deco.blueprint.tooltip").withStyle(ChatFormatting.GRAY));
			}
		});
	}

	private static RegistryObject<Item> block(RegistryObject<Block> block) {
		return block(block, new Item.Properties());
	}

	private static RegistryObject<Item> block(RegistryObject<Block> block, Item.Properties properties) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
	}
}
