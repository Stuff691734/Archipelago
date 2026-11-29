package net.stuff691734.archipelago.events.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.ArchipelagoPersistentState;
import net.stuff691734.archipelago.ftbquests.implementations.FTBServerImpl;
import net.stuff691734.archipelago.ftbquests.implementations.FTBUtilsImpl;
import net.stuff691734.archipelago.implementations.ServerImpl;
import net.stuff691734.archipelago.implementations.UtilsImpl;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;
import net.stuff691734.archipelagoLib.archipelagoClient.ArchipelagoClient;

public class ServerStartingEvent {
    @SubscribeEvent
    public void onEvent(net.neoforged.neoforge.event.server.ServerStartingEvent event) {
        Archipelago.setServer(event.getServer());

        ArchipelagoPersistentState state = ArchipelagoPersistentState.getInstance(event.getServer());

        if (!state.slotData.isEmpty()) {
            Archipelago.slotData = new SlotData(state.slotData);
        }
        Archipelago.logic = new Logic(state, Archipelago.slotData);

        UtilsImpl utils;
        ServerImpl server;
        if (ModList.get().isLoaded("ftbquests")) {
            utils = new FTBUtilsImpl();
            server = new FTBServerImpl(event.getServer());
        } else {
            utils = new UtilsImpl();
            server = new ServerImpl(event.getServer());
        }

        Archipelago.client = new ArchipelagoClient(utils, server, state);
    }
}
