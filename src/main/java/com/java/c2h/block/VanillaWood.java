package com.java.c2h.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public enum VanillaWood {
    OAK("oak", () -> Blocks.OAK_PLANKS),
    SPRUCE("spruce", () -> Blocks.SPRUCE_PLANKS),
    BIRCH("birch", () -> Blocks.BIRCH_PLANKS),
    JUNGLE("jungle", () -> Blocks.JUNGLE_PLANKS),
    ACACIA("acacia", () -> Blocks.ACACIA_PLANKS),
    DARK_OAK("dark_oak", () -> Blocks.DARK_OAK_PLANKS),
    MANGROVE("mangrove", () -> Blocks.MANGROVE_PLANKS),
    CHERRY("cherry", () -> Blocks.CHERRY_PLANKS),
    BAMBOO("bamboo", () -> Blocks.BAMBOO_PLANKS),
    CRIMSON("crimson", () -> Blocks.CRIMSON_PLANKS),
    WARPED("warped", () -> Blocks.WARPED_PLANKS);

    public static final List<VanillaWood> NON_OAK = Arrays.stream(values()).filter(wood -> wood != OAK).toList();

    private final String id;
    private final Supplier<Block> planks;

    VanillaWood(String id, Supplier<Block> planks) {
        this.id = id;
        this.planks = planks;
    }

    public String id() {
        return id;
    }

    public Block planks() {
        return planks.get();
    }

    public Item plankItem() {
        return planks().asItem();
    }
}
