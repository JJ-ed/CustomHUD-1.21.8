package net.vailoces.customHUD.Payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SanityPayload(int sanity) implements CustomPacketPayload {

    public static final Type<SanityPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("customhud", "sanity")
    );

    public static final StreamCodec<ByteBuf, SanityPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, SanityPayload::sanity,
                    SanityPayload::new
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
