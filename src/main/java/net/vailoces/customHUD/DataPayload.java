package net.vailoces.customHUD;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import java.util.Map;
import java.util.HashMap;

// Server -> Client packet carrying the player's current data score.
// Sent per-player from PlayerTickEvent.Post so the client always has an up-to-date value without needing the "sanity" objective on a display slot.
public record DataPayload(Map<String, Integer> values) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DataPayload> TYPE=
            new CustomPacketPayload.Type<>(
                    Identifier.fromNamespaceAndPath("customhud", "scoreboard_obj"));

    public static final StreamCodec<ByteBuf, DataPayload> STREAM_CODEC =
            ByteBufCodecs.map(
                    HashMap::new,
                    ByteBufCodecs.STRING_UTF8,
                    ByteBufCodecs.INT
                    ).map(DataPayload::new,
                    dataPayload -> new HashMap<>(dataPayload.values())
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

