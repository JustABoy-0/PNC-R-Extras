package net.mcreator.usefulmod.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MappedRegistry.class)
public abstract class VBEEntitiesFixMixin {

    @Unique
    private static boolean usefulmod$isVBEEntitiesCall() {
        for (StackTraceElement el : Thread.currentThread().getStackTrace()) {
            if (el.getClassName().equals("com.vbextras.registry.VBEEntities")) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "validateWrite()V", at = @At("HEAD"), cancellable = true)
    private void usefulmod$allowVBEEntities1(CallbackInfo ci) {
        if (usefulmod$isVBEEntitiesCall()) {
            ci.cancel();
        }
    }

    @Inject(method = "validateWrite(Lnet/minecraft/resources/ResourceKey;)V", at = @At("HEAD"), cancellable = true)
    private void usefulmod$allowVBEEntities2(ResourceKey<?> key, CallbackInfo ci) {
        if (usefulmod$isVBEEntitiesCall()) {
            ci.cancel();
        }
    }
}
