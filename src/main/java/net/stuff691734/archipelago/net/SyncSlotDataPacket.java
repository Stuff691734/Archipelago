package net.stuff691734.archipelago.net;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class SyncSlotDataPacket {
    private final Map<String, String> slotData;

    public SyncSlotDataPacket(Map<String, String> slotData) {
        this.slotData = slotData;
    }

    public SyncSlotDataPacket(PacketBuffer friendlyByteBuf) {
        this.slotData = new HashMap<>();
        while (friendlyByteBuf.readableBytes() != 0) {
            slotData.put(friendlyByteBuf.readString(), friendlyByteBuf.readString());
        }
    }

    public void encode(PacketBuffer friendlyByteBuf) {
        for (Map.Entry<String, String> entry : slotData.entrySet()) {
            friendlyByteBuf.writeString(entry.getKey());
            friendlyByteBuf.writeString(entry.getValue());
        }
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> {
                        Archipelago.LOGGER.info("Got archipelago slot data from server.");
                        Archipelago.slotData = new SlotData(this.slotData);
                        Archipelago.logic = Archipelago.logic.updateSlotData(Archipelago.slotData);
                    }
            );
        });
        context.get().setPacketHandled(true);
    }
}
