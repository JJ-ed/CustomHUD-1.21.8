package net.vailoces.customHUD;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record mangPayload(int mang) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<mangPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("customhud", "mang")
    );

    public static final StreamCodec<ByteBuf, mangPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, mangPayload::mang,
                    mangPayload::new
            );
    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
