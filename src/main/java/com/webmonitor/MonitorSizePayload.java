package com.webmonitor;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MonitorSizePayload(BlockPos pos, int width, int height) implements CustomPacketPayload {
    public static final Type<MonitorSizePayload> TYPE = new Type<>(WebMonitor.id("monitor_size"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MonitorSizePayload> CODEC =
        StreamCodec.composite(BlockPos.STREAM_CODEC, MonitorSizePayload::pos,
            ByteBufCodecs.VAR_INT, MonitorSizePayload::width,
            ByteBufCodecs.VAR_INT, MonitorSizePayload::height, MonitorSizePayload::new);
    @Override public Type<MonitorSizePayload> type() { return TYPE; }
}
