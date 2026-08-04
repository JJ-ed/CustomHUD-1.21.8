package net.vailoces.customHUD;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

// Server -> Client packet carrying the player's current data score.
// Sent per-player from PlayerTickEvent.Post so the client always has an up-to-date value without needing the "sanity" objective on a display slot.
public record sanityPayload(int sanity) implements CustomPacketPayload {
    public static final Type<sanityPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("customhud", "sanity")
    );

    public static final StreamCodec<ByteBuf, sanityPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, sanityPayload::sanity,
                    sanityPayload::new
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

