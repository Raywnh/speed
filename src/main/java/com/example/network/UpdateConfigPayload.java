package com.example.network;

import com.example.TemplateMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateConfigPayload(double speed, int tickRate, double knockback) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(TemplateMod.id("update_config"));

    public static final StreamCodec<FriendlyByteBuf, UpdateConfigPayload> STREAM_CODEC = CustomPacketPayload.codec(
            UpdateConfigPayload::write,
            UpdateConfigPayload::new
    );

    public UpdateConfigPayload(FriendlyByteBuf buf) {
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
