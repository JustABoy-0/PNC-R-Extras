package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.util.GrayBundleContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BundleContents.class, priority = 1500)
public abstract class BundleContentsWeightMixin {

    // Only clamp 64M items to 1/512 weight when actively interacting with the grey bundle
    @Inject(method = "getWeight", at = @At("HEAD"), cancellable = true)
    private static void clampGrayBundleItemWeight(ItemStack stack, CallbackInfoReturnable<Fraction> cir) {
        if (GrayBundleContext.isActive() && stack.getMaxStackSize() > GrayBundleContext.GRAY_MAX_STACK_SIZE) {
            cir.setReturnValue(Fraction.getFraction(1, GrayBundleContext.GRAY_MAX_STACK_SIZE));
        }
    }

    // Prevent 32-bit Fraction overflow during packet decode / world load when mixing 64M items with other stacks
    @Redirect(
        method = "computeContentWeight",
        at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/math/Fraction;add(Lorg/apache/commons/lang3/math/Fraction;)Lorg/apache/commons/lang3/math/Fraction;")
    )
    private static Fraction safeFractionAdd(Fraction current, Fraction toAdd) {
        try {
            return current.add(toAdd);
        } catch (ArithmeticException e) {
            // Fallback to reduced 512-denominator fraction if mixing 64M + 64/512 denominators overflows int
            double sum = current.doubleValue() + toAdd.doubleValue();
            return Fraction.getFraction((int) Math.round(sum * 512.0), 512);
        }
    }
}
