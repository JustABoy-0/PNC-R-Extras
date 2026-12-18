package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftContainerScreen;
import me.desht.pneumaticcraft.client.gui.upgrademanager.AbstractUpgradeManagerScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractPneumaticCraftContainerScreen.class, remap = false)
public abstract class ChargingStationScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {

    private static final ResourceLocation SLOT_TEX = ResourceLocation.fromNamespaceAndPath("pneumaticcraft", "textures/gui/widget/gui_slot.png");

    protected ChargingStationScreenMixin(AbstractContainerMenu container, Inventory inv, Component displayString) {
        super(container, inv, displayString);
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void drawExtraUpgradeSlotFrames(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if ((Object) this instanceof AbstractUpgradeManagerScreen) {
            int[][] extraCoords = {
                {98, 34}, {98, 52}, {98, 70},
                {44, 88}, {62, 88}, {80, 88}, {98, 88}
            };

            for (int[] coord : extraCoords) {
                graphics.blit(SLOT_TEX, this.leftPos + coord[0] - 1, this.topPos + coord[1] - 1, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
