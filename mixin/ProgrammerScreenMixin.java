package net.mcreator.usefulmod.mixin;

import net.mcreator.usefulmod.pnctext.ProgWidgetConditionText;
import net.mcreator.usefulmod.pnctext.ProgWidgetSetVariable;
import me.desht.pneumaticcraft.api.drone.IProgWidget;
import me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftContainerScreen;
import me.desht.pneumaticcraft.client.gui.ProgrammerScreen;
import me.desht.pneumaticcraft.client.gui.ProgrammerWidgetAreaRenderer;
import me.desht.pneumaticcraft.common.block.entity.drone.ProgrammerBlockEntity;
import me.desht.pneumaticcraft.common.inventory.ProgrammerMenu;
import me.desht.pneumaticcraft.common.network.NetworkHandler;
import me.desht.pneumaticcraft.common.network.PacketProgrammerSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ProgrammerScreen.class, remap = false)
public abstract class ProgrammerScreenMixin extends AbstractPneumaticCraftContainerScreen<ProgrammerMenu, ProgrammerBlockEntity> {

    @Shadow private ProgrammerWidgetAreaRenderer programmerUnit;

    protected ProgrammerScreenMixin(ProgrammerMenu container, Inventory inv, Component displayString) {
        super(container, inv, displayString);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void cycleCustomWidgetsOnRightClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 1 && programmerUnit != null) {
            IProgWidget hovered = programmerUnit.getHoveredWidget((int) mouseX, (int) mouseY);
            if (hovered instanceof ProgWidgetConditionText condText) {
                condText.cycleMode();
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (this.te != null) {
                    NetworkHandler.sendToServer(PacketProgrammerSync.forBlockEntity(this.te));
                }
                cir.setReturnValue(true);
            } else if (hovered instanceof ProgWidgetSetVariable setVar) {
                setVar.cycleOpMode();
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (this.te != null) {
                    NetworkHandler.sendToServer(PacketProgrammerSync.forBlockEntity(this.te));
                }
                cir.setReturnValue(true);
            }
        }
    }
}
