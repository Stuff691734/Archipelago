package net.stuff691734.archipelago.net;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;

import java.util.Map;

public record SyncSlotDataPacket(Map<String, String> slotData) implements CustomPacketPayload {
    public static Type<SyncSlotDataPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Archipelago.MODID, "sync_slot_data_packet"));

    public static StreamCodec<ByteBuf, SyncSlotDataPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(Codec.unboundedMap(Codec.STRING, Codec.STRING), NbtAccounter::defaultQuota),
            SyncSlotDataPacket::slotData,
            SyncSlotDataPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler {
        public static void handle(SyncSlotDataPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                Archipelago.LOGGER.info("Got archipelago slot data from server.");
                Archipelago.slotData = new SlotData(packet.slotData);
                Archipelago.logic = Archipelago.logic.updateSlotData(Archipelago.slotData);
            });
        }
    }
}
