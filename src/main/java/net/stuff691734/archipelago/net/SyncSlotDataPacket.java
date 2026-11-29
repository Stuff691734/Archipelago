package net.stuff691734.archipelago.net;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.NetworkEvent;
import net.neoforged.neoforge.network.simple.MessageFunctions;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;

import java.util.HashMap;
import java.util.Map;

public class SyncSlotDataPacket {
    private final Map<String, String> slotData;

    public SyncSlotDataPacket(Map<String, String> slotData) {
        this.slotData = slotData;
    }

    public static class Encoder implements MessageFunctions.MessageEncoder<SyncSlotDataPacket> {
        @Override
        public void encode(SyncSlotDataPacket message, FriendlyByteBuf buffer) {
            for (Map.Entry<String, String> entry : message.slotData.entrySet()) {
                buffer.writeUtf(entry.getKey());
                buffer.writeUtf(entry.getValue());
            }
        }
    }

    public static class Decoder implements MessageFunctions.MessageDecoder<SyncSlotDataPacket> {
        @Override
        public SyncSlotDataPacket decode(FriendlyByteBuf buffer) {
            Map<String, String> slotData = new HashMap<>();
            while (buffer.readableBytes() != 0) {
                slotData.put(buffer.readUtf(), buffer.readUtf());
            }

            return new SyncSlotDataPacket(slotData);
        }
    }

    public static class Handler implements MessageFunctions.MessageConsumer<SyncSlotDataPacket> {
        @Override
        public void handle(SyncSlotDataPacket packet, NetworkEvent.Context context) {
            context.enqueueWork(() -> {
                if (FMLEnvironment.dist.isClient()) {
                    Archipelago.LOGGER.info("Got archipelago slot data from server.");
                    Archipelago.slotData = new SlotData(packet.slotData);
                    Archipelago.logic = Archipelago.logic.updateSlotData(Archipelago.slotData);
                }
            });
            context.setPacketHandled(true);
        }
    }
}
