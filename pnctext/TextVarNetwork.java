package net.mcreator.usefulmod.pnctext;


import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public class TextVarNetwork {

    // C2S: Player types into Remote text box
    public record SetTextVarPayload(String varName, String value) implements CustomPacketPayload {
        public static final Type<SetTextVarPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("useful_mod", "set_text_var"));

        public static final StreamCodec<ByteBuf, SetTextVarPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SetTextVarPayload::varName,
            ByteBufCodecs.STRING_UTF8, SetTextVarPayload::value,
            SetTextVarPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // S2C: Sync resolved variables to client cache
    public record SyncTextVarsPayload(Map<String, String> vars) implements CustomPacketPayload {
        public static final Type<SyncTextVarsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("useful_mod", "sync_text_vars"));

        public static final StreamCodec<ByteBuf, SyncTextVarsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8),
            SyncTextVarsPayload::vars,
            SyncTextVarsPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(SetTextVarPayload.TYPE, SetTextVarPayload.STREAM_CODEC, TextVarNetwork::handleSetOnServer);
        registrar.playToClient(SyncTextVarsPayload.TYPE, SyncTextVarsPayload.STREAM_CODEC, TextVarNetwork::handleSyncOnClient);
    }

    private static void handleSetOnServer(SetTextVarPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ServerLevel level = player.serverLevel();
                TextVarSavedData data = TextVarSavedData.get(level);
                data.setVar(player.getUUID(), payload.varName(), payload.value());
                syncToPlayer(player, data);
            }
        });
    }

    private static void handleSyncOnClient(SyncTextVarsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            TextVarSavedData.CLIENT_CACHE.clear();
            TextVarSavedData.CLIENT_CACHE.putAll(payload.vars());
        });
    }

    public static void syncToPlayer(ServerPlayer player, TextVarSavedData data) {
        Map<String, String> merged = new HashMap<>();
        data.globalVars.forEach((k, v) -> merged.put("%" + k, v));
        data.playerVars.getOrDefault(player.getUUID(), Map.of()).forEach((k, v) -> merged.put("#" + k, v));
        PacketDistributor.sendToPlayer(player, new SyncTextVarsPayload(merged));
    }
}
