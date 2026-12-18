package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.common.block.entity.utility.ChargingStationBlockEntity;
import me.desht.pneumaticcraft.common.inventory.ChargingStationUpgradeManagerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;

@Mixin(value = ChargingStationUpgradeManagerMenu.class, remap = false)
public abstract class ChargingStationMenuMixin extends AbstractContainerMenu {

    protected ChargingStationMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/core/BlockPos;)V",
        at = @At(
            value = "INVOKE",
            target = "Lme/desht/pneumaticcraft/common/inventory/ChargingStationUpgradeManagerMenu;addPlayerSlots(Lnet/minecraft/world/entity/player/Inventory;I)V"
        )
    )
    private void addExtraItemUpgradeSlots(MenuType<?> type, int windowId, Inventory inv, BlockPos pos, CallbackInfo ci) {
        try {
            ChargingStationUpgradeManagerMenu self = (ChargingStationUpgradeManagerMenu) (Object) this;
            ChargingStationBlockEntity te = self.blockEntity;

            Class<?> slotClass = Class.forName("me.desht.pneumaticcraft.common.inventory.ChargingStationUpgradeManagerMenu$UpgradeSlot");
            Constructor<?> ctor = slotClass.getDeclaredConstructors()[0];
            ctor.setAccessible(true);

            int[][] extraCoords = {
                {98, 34}, {98, 52}, {98, 70},
                {44, 88}, {62, 88}, {80, 88}, {98, 88}
            };

            for (int i = 0; i < 7; i++) {
                int x = extraCoords[i][0];
                int y = extraCoords[i][1];
                Slot slot = (Slot) ctor.newInstance(self, te, 9 + i, x, y);
                this.addSlot(slot);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to add extra upgrade slots", e);
        }
    }
}
