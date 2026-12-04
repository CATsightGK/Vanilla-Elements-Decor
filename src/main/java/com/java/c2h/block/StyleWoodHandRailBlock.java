package com.java.c2h.block;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;

public class StyleWoodHandRailBlock extends Block {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<RailShape> SHAPE = EnumProperty.create("shape", RailShape.class);

	public StyleWoodHandRailBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(1f, 10f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
				.setValue(SHAPE, RailShape.STRAIGHT));
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 0;
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, SHAPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
		return state.setValue(SHAPE, connectionShape(state, context.getLevel(), context.getClickedPos()));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
			BlockPos pos, BlockPos neighborPos) {
		return direction.getAxis().isHorizontal()
				? state.setValue(SHAPE, connectionShape(state, level, pos))
				: super.updateShape(state, direction, neighbor, level, pos, neighborPos);
	}

	private RailShape connectionShape(BlockState state, BlockGetter level, BlockPos pos) {
		for (Direction joint : Direction.Plane.HORIZONTAL) {
			if (!level.getBlockState(pos.relative(joint)).is(this)) {
				continue;
			}
			Direction end = otherCornerLeg(level, pos, joint);
			if (end == null || !pointsToward(level.getBlockState(pos.relative(end)), end)) {
				continue;
			}
			BlockPos otherPos = pos.relative(joint);
			Direction otherEnd = otherCornerLeg(level, otherPos, joint.getOpposite());
			if (otherEnd != null && pointsToward(level.getBlockState(otherPos.relative(otherEnd)), otherEnd)) {
				return RailShape.between(joint, end);
			}
		}

		// Straight tops run across the facing, with a centered opening at either end.
		Direction along = connectedEnd(level, pos, state.getValue(FACING).getClockWise());
		Direction across = connectedEnd(level, pos, state.getValue(FACING));
		if (along == null || across == null) {
			return RailShape.STRAIGHT;
		}
		// Keep the straight end available to a perpendicular rail that may turn into it.
		if (level.getBlockState(pos.relative(along.getOpposite())).is(this)) {
			return RailShape.STRAIGHT;
		}
		return RailShape.between(along, across);
	}

	private Direction otherCornerLeg(BlockGetter level, BlockPos pos, Direction joint) {
		Direction leg = null;
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			if (direction == joint || !level.getBlockState(pos.relative(direction)).is(this)) {
				continue;
			}
			if (leg != null || direction.getAxis() == joint.getAxis()) {
				return null;
			}
			leg = direction;
		}
		return leg;
	}

	private Direction connectedEnd(BlockGetter level, BlockPos pos, Direction direction) {
		Direction opposite = direction.getOpposite();
		boolean forward = pointsToward(level.getBlockState(pos.relative(direction)), direction);
		boolean backward = pointsToward(level.getBlockState(pos.relative(opposite)), opposite);
		if (forward == backward) {
			return null;
		}
		return forward ? direction : opposite;
	}

	private boolean pointsToward(BlockState neighbor, Direction direction) {
		return neighbor.is(this) && neighbor.getValue(FACING).getAxis() != direction.getAxis();
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		RailShape shape = state.getValue(SHAPE);
		if (shape != RailShape.STRAIGHT) {
			Direction start = rot.rotate(shape.start);
			state = state.setValue(SHAPE, RailShape.between(start, start.getClockWise()));
		}
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		RailShape shape = state.getValue(SHAPE);
		if (shape != RailShape.STRAIGHT) {
			state = state.setValue(SHAPE, RailShape.between(mirrorIn.mirror(shape.start),
					mirrorIn.mirror(shape.start.getClockWise())));
		}
		return state.setValue(FACING, mirrorIn.mirror(state.getValue(FACING)));
	}

	public enum RailShape implements StringRepresentable {
		STRAIGHT("straight", null),
		NORTH_EAST("north_east", Direction.NORTH),
		SOUTH_EAST("south_east", Direction.EAST),
		SOUTH_WEST("south_west", Direction.SOUTH),
		NORTH_WEST("north_west", Direction.WEST);

		private final String name;
		private final Direction start;

		RailShape(String name, Direction start) {
			this.name = name;
			this.start = start;
		}

		private static RailShape between(Direction first, Direction second) {
			Direction start = first.getClockWise() == second ? first : second;
			return switch (start) {
				case NORTH -> NORTH_EAST;
				case EAST -> SOUTH_EAST;
				case SOUTH -> SOUTH_WEST;
				case WEST -> NORTH_WEST;
				default -> throw new IllegalArgumentException("Rail corners require horizontal directions");
			};
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}
}
