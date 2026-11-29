package net.stuff691734.archipelago.implementations;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ResourceLocationException;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.ModList;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.ArchipelagoPersistentState;
import net.stuff691734.archipelago.ftbquests.implementations.FTBQuestsImplMethods;
import net.stuff691734.archipelagoLib.interfaces.AdvancementInterface;
import net.stuff691734.archipelagoLib.interfaces.ServerInterface;
import net.stuff691734.archipelagoLib.interfaces.UtilsInterface;

import javax.annotation.Nullable;
import java.util.Optional;

public class UtilsImpl implements UtilsInterface {
    @Override
    public boolean isItemId(String itemId) {
        String itemName = itemId.split(" ", 2)[1];
        ItemParser.ItemResult itemParser = null;
        try {
            if (Archipelago.getServer() != null) {
                Optional<HolderLookup.RegistryLookup<Item>> lookup = Archipelago.getServer().registryAccess().lookup(ForgeRegistries.ITEMS.getRegistryKey());
                if (lookup.isPresent()) {
                    itemParser = ItemParser.parseForItem(lookup.get(), new StringReader(itemName));
                }
            }
        } catch (CommandSyntaxException e) {
            Archipelago.LOGGER.error("Unable to parse item: {}", itemName);
        }
        return itemParser != null;
    }

    @Override
    public boolean isAdvancementId(String advancementId) {
        if (Archipelago.getServer() == null) {
            return false;
        }
        ResourceLocation id;
        try {
            id = ResourceLocation.parse(advancementId);
        } catch (ResourceLocationException exception) {
            return false;
        }
        Advancement advancement = Archipelago.getServer().getAdvancements().getAdvancement(id);
        return advancement != null;
    }

    @Override
    public boolean isQuestId(String s) {
        if (ModList.get().isLoaded("ftbquests")) {
            return FTBQuestsImplMethods.isQuestId(s);
        }
        return false;
    }

    @Override
    public boolean isBetterQuestingQuestId(String questName) {
        return false;
    }

    @Override
    public void sendMessage(String s) {
        Component message = Component.literal(s);
        Archipelago.executeOnServer((server) -> {
            server.sendSystemMessage(message);

            for(ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(message);
            }
        });
    }

    @Override
    public void sendMessageTranslatable(String s, Object... args) {
        Component message = Component.translatable(s, args);
        Archipelago.executeOnServer((server) -> {
            server.sendSystemMessage(message);

            for(ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(message);
            }
        });
    }

    @Override
    public void giveItem(ServerInterface serverInterface, AdvancementInterface advancementInterface, Long aLong) {
        Advancement advancement = (Advancement) advancementInterface.getAdvancement();
        if (advancement.getDisplay() != null) {
            this.giveItem(serverInterface, advancement.getDisplay().getIcon(), aLong);
        }
    }

    @Override
    public void giveItem(ServerInterface server, String item, Long index) {
        String[] strings = item.split(" ", 2);
        int amount = Integer.parseInt(strings[0]);
        try {
            Optional<HolderLookup.RegistryLookup<Item>> lookup = ((MinecraftServer)server.getServer()).registryAccess().lookup(ForgeRegistries.ITEMS.getRegistryKey());
            if (lookup.isPresent()) {
                ItemParser.ItemResult itemResult = ItemParser.parseForItem(lookup.get(), new StringReader(strings[1]));
                ItemInput itemInput = new ItemInput(itemResult.item(), itemResult.nbt());
                this.giveItem(server, itemInput.createItemStack(amount, false), index);
            }
        } catch (CommandSyntaxException ignored) {}
    }

    public void giveItem(ServerInterface serverInterface, ItemStack item, @Nullable Long index) {
        MinecraftServer server = (MinecraftServer) serverInterface.getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ItemStack playerItem = item.copy();
            if (index != null) {
                if (ArchipelagoPersistentState.getInstance(server) != null) {
                    if (ArchipelagoPersistentState.getInstance(server).playerLastCheck.getOrDefault(player.getStringUUID(), 0) < index) {
                        if (!player.addItem(playerItem)) {
                            player.spawnAtLocation(playerItem);
                        }
                    }
                }
            } else {
                if (!player.addItem(playerItem)) {
                    player.spawnAtLocation(playerItem);
                }
            }
        }
    }

    @Override
    public void logInfo(String s) {
        Archipelago.LOGGER.info(s);
    }

    @Override
    public void logError(String s) {
        Archipelago.LOGGER.error(s);
    }
}
