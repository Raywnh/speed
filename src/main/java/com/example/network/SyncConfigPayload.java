package com.example.network;

import com.example.TemplateMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncConfigPayload(double speed, int tickRate, double knockback) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(TemplateMod.id("sync_config"));

    public static final StreamCodec<FriendlyByteBuf, SyncConfigPayload> STREAM_CODEC = CustomPacketPayload.codec(
            SyncConfigPayload::write,
            SyncConfigPayload::new
    );

    public SyncConfigPayload(FriendlyByteBuf buf) {
        this(buf.readDouble(), buf.readInt(), buf.readDouble());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(this.speed);
        buf.writeInt(this.tickRate);
        buf.writeDouble(this.knockback);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
