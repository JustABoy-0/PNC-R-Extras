package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.util.GrayBundleContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BundleItem.class, priority = 1500)
public abstract class BundleItemMixin {

    @Inject(method = "use", at = @At("HEAD"))
    private void preUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        GrayBundleContext.setInHandUse(GrayBundleContext.isGrayBundle(player.getItemInHand(hand)));
    }

    @Inject(method = "use", at = @At("RETURN"))
    private void postUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        GrayBundleContext.clearInHandUse();
    }

    @Inject(method = "getBarWidth", at = @At("HEAD"), cancellable = true)
    private void scaleGrayBundleBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (GrayBundleContext.isGrayBundle(stack)) {
            BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            double ratio = contents.weight().doubleValue() / GrayBundleContext.GRAY_MAX_WEIGHT.doubleValue();
            int width = Math.min(1 + (int) Math.floor(ratio * 12.0), 13);
            cir.setReturnValue(width);
        }
    }

    @Inject(method = "overrideStackedOnOther", at = @At("HEAD"))
    private void preStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.set(GrayBundleContext.isGrayBundle(stack));
    }

    @Inject(method = "overrideStackedOnOther", at = @At("RETURN"))
    private void postStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.clear();
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"))
    private void preOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.set(GrayBundleContext.isGrayBundle(stack));
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("RETURN"))
    private void postOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.clear();
    }
}
