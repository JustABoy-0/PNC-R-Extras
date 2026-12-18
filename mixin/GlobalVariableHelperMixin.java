package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.common.variables.GlobalVariableHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = GlobalVariableHelper.class, remap = false)
public class GlobalVariableHelperMixin {

    @ModifyVariable(method = "getRelevantVariables", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String stripAmpersandVarsFromDiscovery(String text) {
        if (text == null || !text.contains("${&")) return text;
        return text.replaceAll("\\$\\{&&?[a-zA-Z0-9_]+}", "");
    }
}
