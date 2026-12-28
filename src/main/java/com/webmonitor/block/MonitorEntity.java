package com.webmonitor.block;

import com.webmonitor.WebMonitor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class MonitorEntity extends BlockEntity {
    public int width = 1, height = 1, column = 0, row = 0;
    public MonitorEntity(BlockPos pos, BlockState state) { super(WebMonitor.MONITOR_ENTITY, pos, state); }
    public void configure(int width, int height, int column, int row) {
        this.width = width;
        this.height = height;
        this.column = column;
        this.row = row;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
    public boolean isAnchor() { return row == 0 && column == MonitorBlock.center(width); }
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("width", width);
        output.putInt("height", height);
        output.putInt("column", column);
        output.putInt("row", row);
    }
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        width = Math.max(1, Math.min(100, input.getIntOr("width", 1)));
        height = Math.max(1, Math.min(100, input.getIntOr("height", 1)));
        column = Math.max(0, Math.min(width - 1, input.getIntOr("column", 0)));
        row = Math.max(0, Math.min(height - 1, input.getIntOr("row", 0)));
    }
    @Override public net.minecraft.nbt.CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
