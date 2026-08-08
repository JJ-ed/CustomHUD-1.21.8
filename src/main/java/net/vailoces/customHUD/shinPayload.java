package net.vailoces.customHUD;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record shinPayload(int shin) implements CustomPacketPayload {
    public static final Type<shinPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("customhud", "shin")
    );

    public static final StreamCodec<ByteBuf, shinPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, shinPayload::shin,
                    shinPayload::new
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
