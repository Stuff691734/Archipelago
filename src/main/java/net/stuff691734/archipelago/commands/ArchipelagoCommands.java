package net.stuff691734.archipelago.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.implementations.ContextImpl;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ArchipelagoCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("archipelago")
            .then(literal("connect")
                .then(argument("Name", StringArgument.string())
                    .then(argument("WSAddress", StringArgument.greedyString())
                        .executes(ArchipelagoCommands::connectCommand)
                    )
                )
            )
            .then(literal("disconnect")
                .executes(ArchipelagoCommands::disconnectCommand)
            )
            .then(literal("generate")
                .executes((context) -> ArchipelagoCommands.generateCommand(context, false, true))
                .then(argument("SingleLine", BooleanArgument.bool())
                    .executes((context) -> ArchipelagoCommands.generateCommand(context, BooleanArgument.getBool(context, "SingleLine"), true))
                    .then(argument("RemovePermaHidden", BooleanArgument.bool())
                        .executes((context) -> ArchipelagoCommands.generateCommand(context, BooleanArgument.getBool(context, "SingleLine"), BooleanArgument.getBool(context, "RemovePermaHidden")))
                    )
                )
            )
            .then(literal("get")
                .executes(ArchipelagoCommands::getCommand)
                .then(argument("check", StringArgument.greedyString())
                    .executes(ArchipelagoCommands::getSpecificCommand)
                )
            )
            .then(literal("add")
                .then(argument("check", StringArgument.greedyString())
                    .executes(ArchipelagoCommands::addCommand)
                )
            )
            .then(literal("setPassword")
                .executes((context) -> ArchipelagoCommands.passwordCommand(context, ""))
                .then(argument("password", StringArgument.greedyString())
                    .executes((context) -> ArchipelagoCommands.passwordCommand(context, StringArgument.getString(context, "password")))
                )
            )
        );
    }

    public static int disconnectCommand(CommandContext<CommandSourceStack> context) {
        Archipelago.client.disconnect();
        return 0;
    }

    public static int addCommand(CommandContext<CommandSourceStack> context) {
        final String checkName = StringArgument.getString(context, "check");
        String[] itemName = checkName.split(" ",2);
        Archipelago.client.parseItem(itemName[0], itemName[1], null);
        return 0;
    }

    public static int generateCommand(CommandContext<CommandSourceStack> context, boolean singleLine, boolean removePermaHidden) {
        return Archipelago.client.generateCommand(
                Archipelago.logic,
                new ContextImpl(context),
                singleLine,
                removePermaHidden
        );
    }

    public static int connectCommand(CommandContext<CommandSourceStack> context) {
        final String name = StringArgument.getString(context, "Name");
        final String address = StringArgument.getString(context, "WSAddress");
        return Archipelago.client.connectCommand(new ContextImpl(context), name, address);
    }

    public static int passwordCommand(CommandContext<CommandSourceStack> context, String password) {
        return Archipelago.client.setPasswordCommand(new ContextImpl(context), password);
    }

    public static int getCommand(CommandContext<CommandSourceStack> context) {
        return Archipelago.client.getCommand(new ContextImpl(context));
    }

    public static int getSpecificCommand(CommandContext<CommandSourceStack> context) {
        return Archipelago.client.getSpecificCommand(new ContextImpl(context), StringArgument.getString(context, "check"));
    }
}