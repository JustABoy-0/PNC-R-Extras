package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.client.gui.remote.RemoteScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class RemoteKeyMixin extends Screen {

    protected RemoteKeyMixin(Component title) {
        super(title);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void preventInventoryKeyClosingWhenTyping(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof RemoteScreen && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            if (this.getFocused() instanceof EditBox box && box.canConsumeInput()) {
                box.keyPressed(keyCode, scanCode, modifiers);
                cir.setReturnValue(true);
            }
        }
    }
}
