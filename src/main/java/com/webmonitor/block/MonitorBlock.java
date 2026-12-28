package com.webmonitor.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MonitorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MonitorBlock> CODEC = simpleCodec(MonitorBlock::new);
    public MonitorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }
    @Override protected MapCodec<MonitorBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    public static int center(int width) { return (width - 1) / 2; }
    public static BlockPos offset(BlockPos pos, Direction facing, int x, int y) {
        return switch (facing) {
            case NORTH -> pos.offset(x, y, 0);
            case EAST -> pos.offset(0, y, x);
            case SOUTH -> pos.offset(-x, y, 0);
            case WEST -> pos.offset(0, y, -x);
            default -> pos;
        };
    }
    public static BlockPos anchor(BlockPos pos, BlockState state, BlockGetter level) {
        if (!(level.getBlockEntity(pos) instanceof MonitorEntity part)) return pos;
        return offset(pos, state.getValue(FACING), center(part.width) - part.column, -part.row);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    public static boolean resize(Level level, BlockPos origin, int width, int height) {
        if (width < 1 || width > 100 || height < 1 || height > 100) return false;
        BlockState base = level.getBlockState(origin);
        if (!(base.getBlock() instanceof MonitorBlock) || !(level.getBlockEntity(origin) instanceof MonitorEntity anchor)
                || !anchor.isAnchor() || anchor.width != 1 || anchor.height != 1) return false;
        Direction facing = base.getValue(FACING);
        int middle = center(width);
        for (int row = 0; row < height; row++) for (int col = 0; col < width; col++) {
            BlockPos part = offset(origin, facing, col - middle, row);
            if (!level.isInWorldBounds(part) || !level.hasChunkAt(part)
                    || (!part.equals(origin) && !level.getBlockState(part).canBeReplaced())) return false;
        }
        for (int row = 0; row < height; row++) for (int col = 0; col < width; col++) {
            BlockPos pos = offset(origin, facing, col - middle, row);
            if (!pos.equals(origin)) level.setBlock(pos, base, 3);
            if (level.getBlockEntity(pos) instanceof MonitorEntity part) part.configure(width, height, col, row);
        }
        return true;
    }
    private void removeAssembly(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof MonitorEntity part)) return;
        BlockPos origin = anchor(pos, state, level);
        Direction facing = state.getValue(FACING);
        int width = part.width, height = part.height;
        for (int row = 0; row < height; row++) for (int col = 0; col < width; col++) {
            BlockPos other = offset(origin, facing, col - center(width), row);
            if (other.equals(pos) || !level.hasChunkAt(other)) continue;
            BlockState s = level.getBlockState(other);
            if (s.is(this) && s.getValue(FACING) == facing && anchor(other, s, level).equals(origin))
                level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
        }
    }
    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        removeAssembly(level, pos, state);
        return super.playerWillDestroy(level, pos, state, player);
    }
    @Override public void destroy(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state) {
        if (level instanceof Level realLevel) removeAssembly(realLevel, pos, state);
        super.destroy(level, pos, state);
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new MonitorEntity(pos, state); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> Block.box(0, 0, 0, 16, 16, 3);
            case SOUTH -> Block.box(0, 0, 13, 16, 16, 16);
            case EAST -> Block.box(13, 0, 0, 16, 16, 16);
            default -> Block.box(0, 0, 0, 3, 16, 16);
        };
    }
}
