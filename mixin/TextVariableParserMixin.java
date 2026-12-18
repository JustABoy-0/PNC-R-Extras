package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.pnctext.TextVarSavedData;
import me.desht.pneumaticcraft.common.drone.ai.DroneAIManager;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(value = TextVariableParser.class, remap = false)
public class TextVariableParserMixin {

    private static final Pattern AMP_VAR_PATTERN = Pattern.compile("\\$\\{(&&?[a-zA-Z0-9_]+)}");

    @ModifyVariable(method = "<init>(Ljava/lang/String;Ljava/util/UUID;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static String expandOnUuidCtor(String orig, String sameOrig, UUID playerId) {
        return expandAmpersandVars(orig, playerId);
    }

    @ModifyVariable(method = "<init>(Ljava/lang/String;Lme/desht/pneumaticcraft/common/drone/ai/DroneAIManager;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static String expandOnDroneCtor(String orig, String sameOrig, DroneAIManager aiManager) {
        UUID playerId = (aiManager != null && aiManager.getDrone() != null) ? aiManager.getDrone().getOwnerUUID() : null;
        return expandAmpersandVars(orig, playerId);
    }

    private static String expandAmpersandVars(String input, UUID playerId) {
        if (input == null || !input.contains("${&")) return input;

        Matcher matcher = AMP_VAR_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder();
        boolean replaced = false;

        while (matcher.find()) {
            String fullVar = matcher.group(1);
            String value = lookupTextVar(playerId, fullVar);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value != null ? value : ""));
            replaced = true;
        }

        if (!replaced) return input;
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String lookupTextVar(UUID playerId, String fullVar) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            ServerLevel overworld = server.overworld();
            return TextVarSavedData.get(overworld).getVar(playerId, fullVar);
        }
        return TextVarSavedData.CLIENT_CACHE.get(fullVar);
    }
}
