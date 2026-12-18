package net.mcreator.usefulmod.mixin;

import com.google.common.collect.Lists;
import net.mcreator.usefulmod.util.GrayBundleContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Consumer;

@Mixin(targets = "com.blackgear.vanillabackport.common.api.modules.bundle_ui.BundleItemHandler", remap = false)
public abstract class BundleItemHandlerMixin {

    @Shadow @Final private static int FULL_BAR_COLOR;
    @Shadow @Final private static int BAR_COLOR;

    @Inject(method = "overrideStackedOnOther", at = @At("HEAD"))
    private static void preHandlerStackedOnOther(ItemStack bundle, Slot slot, ClickAction action, Player player, Consumer<?> playRemoveSound, Consumer<?> playInsertSound, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.set(GrayBundleContext.isGrayBundle(bundle));
    }

    @Inject(method = "overrideStackedOnOther", at = @At("RETURN"))
    private static void postHandlerStackedOnOther(ItemStack bundle, Slot slot, ClickAction action, Player player, Consumer<?> playRemoveSound, Consumer<?> playInsertSound, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.clear();
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"))
    private static void preHandlerOtherStackedOnMe(ItemStack bundle, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access, Consumer<?> playRemoveSound, Consumer<?> playInsertSound, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.set(GrayBundleContext.isGrayBundle(bundle));
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("RETURN"))
    private static void postHandlerOtherStackedOnMe(ItemStack bundle, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access, Consumer<?> playRemoveSound, Consumer<?> playInsertSound, CallbackInfoReturnable<Boolean> cir) {
        GrayBundleContext.clear();
    }

    @Inject(method = "dropContents", at = @At("HEAD"), cancellable = true)
    private static void dropSingleItemFromGrayBundle(ItemStack bundle, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!GrayBundleContext.isGrayBundle(bundle)) return;

        BundleContents contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) {
            cir.setReturnValue(false);
            return;
        }

        List<ItemStack> items = Lists.newArrayList(contents.items());
        ItemStack first = items.get(0).copy();
        ItemStack single = first.split(1);

        if (first.isEmpty()) {
            items.remove(0);
        } else {
            items.set(0, first);
        }

        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(items));
        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
        player.drop(single, true);
        cir.setReturnValue(true);
    }

    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private static void scaleGrayBundleBarColor(ItemStack bundle, CallbackInfoReturnable<Integer> cir) {
        if (GrayBundleContext.isGrayBundle(bundle)) {
            BundleContents contents = bundle.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            cir.setReturnValue(contents.weight().compareTo(GrayBundleContext.GRAY_MAX_WEIGHT) >= 0 ? FULL_BAR_COLOR : BAR_COLOR);
        }
    }
}
