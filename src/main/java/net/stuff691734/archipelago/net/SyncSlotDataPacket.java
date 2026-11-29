package net.stuff691734.archipelago.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.PlayPayloadContext;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;

import java.util.HashMap;
import java.util.Map;

public class SyncSlotDataPacket implements CustomPacketPayload {
    private final Map<String, String> slotData;

    public static ResourceLocation ID = new ResourceLocation(Archipelago.MODID, "sync_slot_data_packet");

    public SyncSlotDataPacket(Map<String, String> slotData) {
        this.slotData = slotData;
    }

    public SyncSlotDataPacket(FriendlyByteBuf friendlyByteBuf) {
        this.slotData = new HashMap<>();
        while (friendlyByteBuf.readableBytes() != 0) {
            slotData.put(friendlyByteBuf.readUtf(), friendlyByteBuf.readUtf());
        }
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        for (Map.Entry<String, String> entry : slotData.entrySet()) {
                buffer.writeUtf(entry.getKey());
                buffer.writeUtf(entry.getValue());
            }
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static class Handler {
        public static void handle(SyncSlotDataPacket packet, PlayPayloadContext context) {
            context.workHandler().submitAsync(() -> {
                Archipelago.LOGGER.info("Got archipelago slot data from server.");
                Archipelago.slotData = new SlotData(packet.slotData);
                Archipelago.logic = Archipelago.logic.updateSlotData(Archipelago.slotData);
            });
        }
    }
}
