package net.mcreator.usefulmod.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.math.Fraction;

public class GrayBundleContext {
    public static final Fraction GRAY_MAX_WEIGHT = Fraction.getFraction(128, 1);
    public static final int GRAY_MAX_STACK_SIZE = 512;

    private static final ResourceLocation GRAY_BUNDLE_ID = ResourceLocation.withDefaultNamespace("gray_bundle");
    private static final ThreadLocal<Boolean> IS_GRAY_BUNDLE = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> IS_IN_HAND_USE = ThreadLocal.withInitial(() -> false);

    public static boolean isGrayBundle(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(GRAY_BUNDLE_ID);
    }

    public static void set(boolean isGray) {
        IS_GRAY_BUNDLE.set(isGray);
    }

    public static boolean isActive() {
        return IS_GRAY_BUNDLE.get();
    }

    public static void clear() {
        IS_GRAY_BUNDLE.remove();
    }

    public static void setInHandUse(boolean inHand) {
        IS_IN_HAND_USE.set(inHand);
    }

    public static boolean isInHandUse() {
        return IS_IN_HAND_USE.get();
    }

    public static void clearInHandUse() {
        IS_IN_HAND_USE.remove();
    }
}
