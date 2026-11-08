package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class RailPlacement {
	private final LevelReader view;
	private final Long2ObjectMap<BlockState> overlay;
	private final Map<BlockPos, BlockState> written;

	private RailPlacement(LevelReader view, Long2ObjectMap<BlockState> overlay, Map<BlockPos, BlockState> written) {
		this.view = view;
		this.overlay = overlay;
		this.written = written;
	}

	static void place(LevelReader view, Long2ObjectMap<BlockState> overlay, Map<BlockPos, BlockState> written, BlockPos pos, boolean hasSignal) {
		BlockState state = view.getBlockState(pos);
		if (!BaseRailBlock.isRail(state)) {
			return;
		}

		RailPlacement placement = new RailPlacement(view, overlay, written);
		Rail rail = placement.new Rail(pos, state);
		rail.place(hasSignal, state.getValue(rail.block.getShapeProperty()));
	}

	private void set(BlockPos pos, BlockState state) {
		overlay.put(pos.asLong(), state);
		written.put(pos.immutable(), state);
	}

	private boolean isRail(BlockPos pos) {
		return BaseRailBlock.isRail(view.getBlockState(pos));
	}

	private final class Rail {
		private final BlockPos pos;
		private final BaseRailBlock block;
		private BlockState state;
		private final boolean isStraight;
		private final List<BlockPos> connections = new ArrayList<>();

		Rail(BlockPos pos, BlockState state) {
			this.pos = pos;
			this.state = state;
			this.block = (BaseRailBlock) state.getBlock();
			this.isStraight = block.isStraight();
			updateConnections(state.getValue(block.getShapeProperty()));
		}

		private void updateConnections(RailShape shape) {
			connections.clear();
			switch (shape) {
				case NORTH_SOUTH -> {
					connections.add(pos.north());
					connections.add(pos.south());
				}
				case EAST_WEST -> {
					connections.add(pos.west());
					connections.add(pos.east());
				}
				case ASCENDING_EAST -> {
					connections.add(pos.west());
					connections.add(pos.east().above());
				}
				case ASCENDING_WEST -> {
					connections.add(pos.west().above());
					connections.add(pos.east());
				}
				case ASCENDING_NORTH -> {
					connections.add(pos.north().above());
					connections.add(pos.south());
				}
				case ASCENDING_SOUTH -> {
					connections.add(pos.north());
					connections.add(pos.south().above());
				}
				case SOUTH_EAST -> {
					connections.add(pos.east());
					connections.add(pos.south());
				}
				case SOUTH_WEST -> {
					connections.add(pos.west());
					connections.add(pos.south());
				}
				case NORTH_WEST -> {
					connections.add(pos.west());
					connections.add(pos.north());
				}
				case NORTH_EAST -> {
					connections.add(pos.east());
					connections.add(pos.north());
				}
			}
		}

		private void removeSoftConnections() {
			for (int i = 0; i < connections.size(); i++) {
				Rail rail = getRail(connections.get(i));
				if (rail != null && rail.connectsTo(this)) {
					connections.set(i, rail.pos);
				}
				else {
					connections.remove(i--);
				}
			}
		}

		private Rail getRail(BlockPos at) {
			for (BlockPos test : new BlockPos[]{at, at.above(), at.below()}) {
				BlockState testState = view.getBlockState(test);
				if (BaseRailBlock.isRail(testState)) {
					return new Rail(test, testState);
				}
			}

			return null;
		}

		private boolean connectsTo(Rail rail) {
			return hasConnection(rail.pos);
		}

		private boolean hasConnection(BlockPos railPos) {
			for (BlockPos connection : connections) {
				if (connection.getX() == railPos.getX() && connection.getZ() == railPos.getZ()) {
					return true;
				}
			}

			return false;
		}

		private boolean canConnectTo(Rail rail) {
			return connectsTo(rail) || connections.size() != 2;
		}

		private RailShape ascend(RailShape shape) {
			if (shape == RailShape.NORTH_SOUTH) {
				if (isRail(pos.north().above())) {
					shape = RailShape.ASCENDING_NORTH;
				}

				if (isRail(pos.south().above())) {
					shape = RailShape.ASCENDING_SOUTH;
				}
			}

			if (shape == RailShape.EAST_WEST) {
				if (isRail(pos.east().above())) {
					shape = RailShape.ASCENDING_EAST;
				}

				if (isRail(pos.west().above())) {
					shape = RailShape.ASCENDING_WEST;
				}
			}

			return shape;
		}

		private void connectTo(Rail rail) {
			connections.add(rail.pos);
			boolean n = hasConnection(pos.north());
			boolean s = hasConnection(pos.south());
			boolean w = hasConnection(pos.west());
			boolean e = hasConnection(pos.east());
			RailShape shape = null;
			if (n || s) {
				shape = RailShape.NORTH_SOUTH;
			}

			if (w || e) {
				shape = RailShape.EAST_WEST;
			}

			if (!isStraight) {
				if (s && e && !n && !w) {
					shape = RailShape.SOUTH_EAST;
				}

				if (s && w && !n && !e) {
					shape = RailShape.SOUTH_WEST;
				}

				if (n && w && !s && !e) {
					shape = RailShape.NORTH_WEST;
				}

				if (n && e && !s && !w) {
					shape = RailShape.NORTH_EAST;
				}
			}

			shape = ascend(shape);
			if (shape == null) {
				shape = RailShape.NORTH_SOUTH;
			}

			state = state.setValue(block.getShapeProperty(), shape);
			set(pos, state);
		}

		private boolean hasNeighborRail(BlockPos railPos) {
			Rail neighbor = getRail(railPos);
			if (neighbor == null) {
				return false;
			}

			neighbor.removeSoftConnections();
			return neighbor.canConnectTo(this);
		}

		void place(boolean hasSignal, RailShape defaultShape) {
			boolean n = hasNeighborRail(pos.north());
			boolean s = hasNeighborRail(pos.south());
			boolean w = hasNeighborRail(pos.west());
			boolean e = hasNeighborRail(pos.east());
			RailShape shape = null;
			boolean northOrSouth = n || s;
			boolean westOrEast = w || e;
			if (northOrSouth && !westOrEast) {
				shape = RailShape.NORTH_SOUTH;
			}

			if (westOrEast && !northOrSouth) {
				shape = RailShape.EAST_WEST;
			}

			boolean southAndEast = s && e;
			boolean southAndWest = s && w;
			boolean northAndEast = n && e;
			boolean northAndWest = n && w;
			if (!isStraight) {
				if (southAndEast && !n && !w) {
					shape = RailShape.SOUTH_EAST;
				}

				if (southAndWest && !n && !e) {
					shape = RailShape.SOUTH_WEST;
				}

				if (northAndWest && !s && !e) {
					shape = RailShape.NORTH_WEST;
				}

				if (northAndEast && !s && !w) {
					shape = RailShape.NORTH_EAST;
				}
			}

			if (shape == null) {
				if (northOrSouth && westOrEast) {
					shape = defaultShape;
				}
				else if (northOrSouth) {
					shape = RailShape.NORTH_SOUTH;
				}
				else if (westOrEast) {
					shape = RailShape.EAST_WEST;
				}

				if (!isStraight) {
					if (hasSignal) {
						if (southAndEast) {
							shape = RailShape.SOUTH_EAST;
						}

						if (southAndWest) {
							shape = RailShape.SOUTH_WEST;
						}

						if (northAndEast) {
							shape = RailShape.NORTH_EAST;
						}

						if (northAndWest) {
							shape = RailShape.NORTH_WEST;
						}
					}
					else {
						if (northAndWest) {
							shape = RailShape.NORTH_WEST;
						}

						if (northAndEast) {
							shape = RailShape.NORTH_EAST;
						}

						if (southAndWest) {
							shape = RailShape.SOUTH_WEST;
						}

						if (southAndEast) {
							shape = RailShape.SOUTH_EAST;
						}
					}
				}
			}

			shape = ascend(shape);
			if (shape == null) {
				shape = defaultShape;
			}

			updateConnections(shape);
			state = state.setValue(block.getShapeProperty(), shape);
			set(pos, state);

			for (BlockPos connection : List.copyOf(connections)) {
				Rail neighbor = getRail(connection);
				if (neighbor != null) {
					neighbor.removeSoftConnections();
					if (neighbor.canConnectTo(this)) {
						neighbor.connectTo(this);
					}
				}
			}
		}
	}
}
