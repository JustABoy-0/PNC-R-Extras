package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.common.inventory.handler.ChargeableItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ChargeableItemHandler.class, remap = false)
public class ChargeableItemHandlerMixin {
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 9))
    private static int expandSlots(int original) {
        return 16;
    }
}
