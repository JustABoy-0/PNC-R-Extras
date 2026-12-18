package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.client.gui.remote.RemoteEditorScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RemoteEditorScreen.class, remap = false)
public abstract class RemoteEditorScreenMixin extends Screen {

    protected RemoteEditorScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addAmpersandBoxPreviews(CallbackInfo ci) {
        this.addRenderableOnly((graphics, mouseX, mouseY, partialTick) -> {
            for (GuiEventListener child : this.children()) {
                if (child instanceof AbstractWidget widget) {
                    String raw = widget.getMessage().getString().trim();
                    if (raw.startsWith("&")) {
                        String varName = usefulmod$parseVarName(raw);
                        int width = usefulmod$parseWidth(raw);
                        int bx = widget.getX();
                        int by = widget.getY() - 1;

                        usefulmod$drawPncrBox(graphics, bx, by, width, 12);
                        graphics.drawString(this.font, varName, bx + 3, by + 2, 0xFF888888, false);
                    }
                }
            }
        });
    }

    @Unique
    private static void usefulmod$drawPncrBox(GuiGraphics graphics, int bx, int by, int bw, int bh) {
        graphics.fill(bx, by, bx + bw, by + 1, 0xFF373737);
        graphics.fill(bx, by, bx + 1, by + bh, 0xFF373737);
        graphics.fill(bx, by + bh - 1, bx + bw, by + bh, 0xFFFFFFFF);
        graphics.fill(bx + bw - 1, by, bx + bw, by + bh, 0xFFFFFFFF);
        graphics.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, 0xFF000000);
    }

    @Unique
    private static String usefulmod$parseVarName(String raw) {
        int colonIdx = raw.indexOf(':');
        return (colonIdx > 1) ? raw.substring(0, colonIdx).trim() : raw;
    }

    @Unique
    private static int usefulmod$parseWidth(String raw) {
        int colonIdx = raw.indexOf(':');
        if (colonIdx > 1) {
            try {
                return Integer.parseInt(raw.substring(colonIdx + 1).trim());
            } catch (NumberFormatException ignored) {}
        }
        return 100;
    }
}
