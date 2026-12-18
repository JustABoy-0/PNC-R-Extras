package net.mcreator.usefulmod.pnctext;

import com.mojang.brigadier.arguments.StringArgumentType;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.UUID;

@EventBusSubscriber(modid = "useful_mod")
public class TextVarEvents {

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        TextVarNetwork.register(event);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TextVarSavedData data = TextVarSavedData.get(player.serverLevel());
            TextVarNetwork.syncToPlayer(player, data);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        // /pncrun <any command with ${#var}, ${%var}, ${&var}, or ${&&var}>
        event.getDispatcher().register(
            Commands.literal("pncrun")
                .requires(src -> src.hasPermission(2))
                .then(Commands.argument("cmd", StringArgumentType.greedyString())
                    .executes(ctx -> {
                        CommandSourceStack src = ctx.getSource();
                        String rawCmd = StringArgumentType.getString(ctx, "cmd");
                        UUID playerId = (src.getEntity() instanceof ServerPlayer sp) ? sp.getUUID() : null;

                        String expanded = TextVariableParser.parseString(rawCmd, playerId)
                            .replaceAll("(-?\\d+),\\s*(-?\\d+),\\s*(-?\\d+)", "$1 $2 $3");
                        src.getServer().getCommands().performPrefixedCommand(src, expanded);
                        return 1;
                    })
                )
        );

        // /pnctext set <varName> <value>  &  /pnctext get <varName>
        event.getDispatcher().register(
            Commands.literal("pnctext")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("set")
                    .then(Commands.argument("var", StringArgumentType.word())
                        .then(Commands.argument("value", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                CommandSourceStack src = ctx.getSource();
                                String varName = StringArgumentType.getString(ctx, "var");
                                String value = StringArgumentType.getString(ctx, "value");
                                if (!varName.startsWith("&")) varName = "&" + varName;

                                UUID playerId = (src.getEntity() instanceof ServerPlayer sp) ? sp.getUUID() : null;
                                TextVarSavedData data = TextVarSavedData.get(src.getLevel());
                                data.setVar(playerId, varName, value);

                                if (src.getEntity() instanceof ServerPlayer sp) {
                                    TextVarNetwork.syncToPlayer(sp, data);
                                } else {
                                    for (ServerPlayer sp : src.getServer().getPlayerList().getPlayers()) {
                                        TextVarNetwork.syncToPlayer(sp, data);
                                    }
                                }
                                final String finalVar = varName;
                                src.sendSuccess(() -> Component.literal("Set " + finalVar + " = " + value), false);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("get")
                    .then(Commands.argument("var", StringArgumentType.word())
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            String varName = StringArgumentType.getString(ctx, "var");
                            if (!varName.startsWith("&")) varName = "&" + varName;

                            UUID playerId = (src.getEntity() instanceof ServerPlayer sp) ? sp.getUUID() : null;
                            String val = TextVarSavedData.get(src.getLevel()).getVar(playerId, varName);
                            final String finalVar = varName;
                            src.sendSuccess(() -> Component.literal(finalVar + " = " + (val != null ? val : "")), false);
                            return 1;
                        })
                    )
                )
        );
    }
}
