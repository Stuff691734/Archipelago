package net.stuff691734.archipelago.events.neoforge;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.ArchipelagoPersistentState;
import net.stuff691734.archipelago.implementations.ServerImpl;
import net.stuff691734.archipelago.implementations.UtilsImpl;
import net.stuff691734.archipelagoLib.Logic;
import net.stuff691734.archipelagoLib.SlotData;
import net.stuff691734.archipelagoLib.archipelagoClient.ArchipelagoClient;
import net.stuff691734.archipelago.commands.ArchipelagoCommands;

public class ServerStartingEvent {
    @SubscribeEvent
    public void onEvent(FMLServerStartingEvent event) {
        Archipelago.setServer(event.getServer());

        ArchipelagoPersistentState state = ArchipelagoPersistentState.getInstance(event.getServer());

        if (!state.slotData.isEmpty()) {
            Archipelago.slotData = new SlotData(state.slotData);
        }
        Archipelago.logic = new Logic(state, Archipelago.slotData);

        UtilsImpl utils = new UtilsImpl();
        ServerImpl server = new ServerImpl(event.getServer());

        Archipelago.client = new ArchipelagoClient(utils, server, state);

        ArchipelagoCommands.register(event.getCommandDispatcher());
    }
}
