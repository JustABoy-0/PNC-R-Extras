package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.common.drone.ai.DroneAIBlockInteraction;
import me.desht.pneumaticcraft.common.drone.ai.DroneAIRightClickBlock;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidgetAreaItemBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DroneAIRightClickBlock.class, remap = false)
public abstract class DroneAIRightClickBlockMixin extends DroneAIBlockInteraction<ProgWidgetAreaItemBase> {

    protected DroneAIRightClickBlockMixin() {
        super(null, null);
    }

    @Inject(method = "rightClick", at = @At("HEAD"), cancellable = true)
    private void bypassRaycastForButcherCraft(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (this.drone == null) return;
        Level level = this.drone.getDroneLevel();
        BlockState state = level.getBlockState(pos);

        if (state.getBlock().getClass().getName().startsWith("com.lance5057.butchercraft.")) {
            FakePlayer fakePlayer = this.drone.getFakePlayer();
            fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, this.drone.getInv().getStackInSlot(0));

            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            ItemInteractionResult res = state.useItemOn(
                fakePlayer.getMainHandItem(),
                level,
                fakePlayer,
                InteractionHand.MAIN_HAND,
                hit
            );
            this.drone.getInv().setStackInSlot(0, fakePlayer.getMainHandItem());
            cir.setReturnValue(res.consumesAction());
        }
    }
}
