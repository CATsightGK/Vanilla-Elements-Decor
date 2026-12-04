/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.java.c2h.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;

import com.java.c2h.block.StyleWoodHandRailBlock;
import com.java.c2h.block.BookshelfPlanksBlock;
import com.java.c2h.block.VanillaWood;
import com.java.c2h.block.ConversionTableBlock;
import com.java.c2h.block.StyleWoodBlockBlock;
import com.java.c2h.block.StairspaintedbrickwhiteBlock;
import com.java.c2h.block.SlabpaintedbrickwhiteBlock;
import com.java.c2h.block.PaintedbrickwhiteBlock;
import com.java.c2h.VsDecoMod;

import java.util.EnumMap;
import java.util.Map;

public class VsDecoModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, VsDecoMod.MODID);
	public static final RegistryObject<Block> PAINTED_BRICK_WHITE;
	public static final RegistryObject<Block> SLAB_PAINTED_BRICK_WHITE;
	public static final RegistryObject<Block> STAIRS_PAINTED_BRICK_WHITE;
	public static final RegistryObject<Block> STYLE_WOOD_BLOCK;
	private static final Map<VanillaWood, RegistryObject<Block>> BEEHIVE_PLANKS = new EnumMap<>(VanillaWood.class);
	private static final Map<VanillaWood, RegistryObject<Block>> BOOKSHELF_PLANKS = new EnumMap<>(VanillaWood.class);
	public static final RegistryObject<Block> STYLE_WOOD_HAND_RAIL;
	public static final RegistryObject<Block> CONVERSION_TABLE;
	static {
		PAINTED_BRICK_WHITE = REGISTRY.register("painted_brick_white", PaintedbrickwhiteBlock::new);
		SLAB_PAINTED_BRICK_WHITE = REGISTRY.register("slab_painted_brick_white", SlabpaintedbrickwhiteBlock::new);
		STAIRS_PAINTED_BRICK_WHITE = REGISTRY.register("stairs_painted_brick_white", StairspaintedbrickwhiteBlock::new);
		STYLE_WOOD_BLOCK = REGISTRY.register("style_wood_block", StyleWoodBlockBlock::new);
		STYLE_WOOD_HAND_RAIL = REGISTRY.register("style_wood_hand_rail", StyleWoodHandRailBlock::new);
		CONVERSION_TABLE = REGISTRY.register("conversion_table", ConversionTableBlock::new);
		for (VanillaWood wood : VanillaWood.NON_OAK) {
			BEEHIVE_PLANKS.put(wood, REGISTRY.register(wood.id() + "_beehive_planks", StyleWoodBlockBlock::new));
		}
		for (VanillaWood wood : VanillaWood.values()) {
			String prefix = wood == VanillaWood.OAK ? "" : wood.id() + "_";
			BOOKSHELF_PLANKS.put(wood, REGISTRY.register(prefix + "chiseled_bookshelf_planks",
					() -> new BookshelfPlanksBlock(wood.planks())));
		}
	}

	public static RegistryObject<Block> beehivePlanks(VanillaWood wood) {
		return BEEHIVE_PLANKS.get(wood);
	}

	public static RegistryObject<Block> bookshelfPlanks(VanillaWood wood) {
		return BOOKSHELF_PLANKS.get(wood);
	}
	// Start of user code block custom blocks
	// End of user code block custom blocks
}
