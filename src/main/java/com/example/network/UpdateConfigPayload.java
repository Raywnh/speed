package com.example.network;

import com.example.TemplateMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateConfigPayload(double speed, int tickRate, double knockback, int mask) implements CustomPacketPayload {
    public static final int MASK_SPEED = 1;
    public static final int MASK_TICK = 2;
    public static final int MASK_KNOCKBACK = 4;
    public static final int MASK_ALL = 7;

    public static final CustomPacketPayload.Type<UpdateConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(TemplateMod.id("update_config"));

    public static final StreamCodec<FriendlyByteBuf, UpdateConfigPayload> STREAM_CODEC = CustomPacketPayload.codec(
            UpdateConfigPayload::write,
            UpdateConfigPayload::new
    );

    public UpdateConfigPayload(double speed, int tickRate, double knockback) {
        this(speed, tickRate, knockback, MASK_ALL);
    }

    public UpdateConfigPayload(FriendlyByteBuf buf) {
        this(buf.readDouble(), buf.readInt(), buf.readDouble(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(this.speed);
        buf.writeInt(this.tickRate);
        buf.writeDouble(this.knockback);
        buf.writeInt(this.mask);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
