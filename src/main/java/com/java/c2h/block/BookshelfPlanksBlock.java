package com.java.c2h.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BookshelfPlanksBlock extends Block {
    private final BlockState originalPlanks;

    public BookshelfPlanksBlock(Block planks) {
        super(Properties.copy(planks));
        originalPlanks = planks.defaultBlockState();
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return originalPlanks.getFlammability(level, pos, direction);
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return originalPlanks.getFireSpreadSpeed(level, pos, direction);
    }
}
