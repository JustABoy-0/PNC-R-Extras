package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.util.GrayBundleContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = BundleContents.Mutable.class, priority = 1500)
public abstract class BundleContentsMutableMixin {

    @Shadow @Final private List<ItemStack> items;
    @Shadow private Fraction weight;

    @Unique
    private boolean usefulmod$isGray = false;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void captureGrayFlagOnInit(BundleContents contents, CallbackInfo ci) {
        if (GrayBundleContext.isActive()) {
            this.usefulmod$isGray = true;
        }
    }

    @Inject(method = "getMaxAmountToAdd", at = @At("HEAD"), cancellable = true)
    private void expandGrayBundleLimit(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (this.usefulmod$isGray) {
            double remaining = GrayBundleContext.GRAY_MAX_WEIGHT.doubleValue() - this.weight.doubleValue();
            if (remaining <= 0.0) {
                cir.setReturnValue(0);
                return;
            }
            int effectiveMaxStack = Math.min(stack.getMaxStackSize(), GrayBundleContext.GRAY_MAX_STACK_SIZE);
            double itemWeight = 1.0 / (double) effectiveMaxStack;
            long maxItems = (long) Math.floor((remaining + 1e-9) / itemWeight);
            int allowed = (int) Math.min(stack.getCount(), Math.min(Integer.MAX_VALUE, maxItems));
            cir.setReturnValue(Math.max(0, allowed));
        }
    }

    @Inject(method = "removeOne", at = @At("HEAD"), cancellable = true)
    private void removeSingleItemWhenUsedInHand(CallbackInfoReturnable<ItemStack> cir) {
        if (GrayBundleContext.isInHandUse() && !this.items.isEmpty()) {
            ItemStack first = this.items.get(0);
            if (first.getCount() > 1) {
                ItemStack single = first.split(1);
                int denom = Math.min(single.getMaxStackSize(), GrayBundleContext.GRAY_MAX_STACK_SIZE);
                this.weight = this.weight.subtract(Fraction.getFraction(1, denom));
                cir.setReturnValue(single);
            }
        }
    }
}
