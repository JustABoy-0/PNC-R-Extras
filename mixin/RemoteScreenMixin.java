package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.pnctext.TextVarNetwork;
import net.mcreator.usefulmod.pnctext.TextVarSavedData;
import me.desht.pneumaticcraft.client.gui.remote.RemoteEditorScreen;
import me.desht.pneumaticcraft.client.gui.remote.RemoteScreen;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(value = RemoteScreen.class, remap = false)
public abstract class RemoteScreenMixin extends Screen {

    @Unique
    private final Map<AbstractWidget, String> usefulmod$dynamicLabels = new HashMap<>();

    protected RemoteScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void replaceAmpersandLabelsWithEditBoxes(CallbackInfo ci) {
        if ((Object) this instanceof RemoteEditorScreen) {
            return;
        }

        usefulmod$dynamicLabels.clear();
        List<AbstractWidget> toReplace = new ArrayList<>();

        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget widget) {
                String msg = widget.getMessage().getString().trim();
                if (msg.startsWith("&")) {
                    toReplace.add(widget);
                } else if (msg.contains("${&")) {
                    usefulmod$dynamicLabels.put(widget, widget.getMessage().getString());
                }
            }
        }

        usefulmod$refreshDynamicLabels();

        for (AbstractWidget oldLabel : toReplace) {
            String raw = oldLabel.getMessage().getString().trim();
            String varName = raw;
            int width = 100;
            int colonIdx = raw.indexOf(':');
            if (colonIdx > 1) {
                varName = raw.substring(0, colonIdx).trim();
                try {
                    width = Integer.parseInt(raw.substring(colonIdx + 1).trim());
                } catch (NumberFormatException ignored) {}
            }

            final String finalVarName = varName;
            int x = oldLabel.getX();
            int y = oldLabel.getY() - 1;

            this.removeWidget(oldLabel);

            // Exact PNC:R recessed beveled input box (dark bevel top/left, white bevel bottom/right, black interior, crisp white text)
            EditBox box = new EditBox(this.font, x + 3, y + 2, width - 6, 10, Component.literal(finalVarName)) {
                @Override
                public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                    int bx = this.getX() - 3;
                    int by = this.getY() - 2;
                    int bw = this.getWidth() + 6;
                    int bh = 12;

                    // Top & left recessed shadow bevel
                    graphics.fill(bx, by, bx + bw, by + 1, 0xFF373737);
                    graphics.fill(bx, by, bx + 1, by + bh, 0xFF373737);
                    // Bottom & right highlight bevel
                    graphics.fill(bx, by + bh - 1, bx + bw, by + bh, 0xFFFFFFFF);
                    graphics.fill(bx + bw - 1, by, bx + bw, by + bh, 0xFFFFFFFF);
                    // Solid black interior
                    graphics.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, 0xFF000000);

                    super.renderWidget(graphics, mouseX, mouseY, partialTick);
                    usefulmod$refreshDynamicLabels();
                }
            };
            box.setBordered(false);
            box.setTextShadow(false);
            box.setTextColor(0xFFFFFFFF);
            box.setTextColorUneditable(0xFFAAAAAA);
            box.setMaxLength(128);
            box.setValue(TextVarSavedData.CLIENT_CACHE.getOrDefault(finalVarName, ""));
            box.setResponder(newVal -> {
                TextVarSavedData.CLIENT_CACHE.put(finalVarName, newVal);
                PacketDistributor.sendToServer(new TextVarNetwork.SetTextVarPayload(finalVarName, newVal));
            });

            this.addRenderableWidget(box);
        }
    }

    @Unique
    private void usefulmod$refreshDynamicLabels() {
        UUID playerId = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getUUID() : null;
        usefulmod$dynamicLabels.forEach((widget, template) ->
            widget.setMessage(Component.literal(TextVariableParser.parseString(template, playerId)))
        );
    }
}
