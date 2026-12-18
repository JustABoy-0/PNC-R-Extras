package net.mcreator.usefulmod.mixin;

import me.desht.pneumaticcraft.common.item.GPSAreaToolItem;
import me.desht.pneumaticcraft.common.registry.ModSounds;
import net.mcreator.usefulmod.client.GPSAreaToolClientHelper; // <-- Updated import
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.item.GPSAreaToolItem", remap = false)
public abstract class GPSAreaToolMixin {

    @Unique
    private static boolean usefulmod$isSneakHeld(Player player) {
        if (player.level().isClientSide) {
            return GPSAreaToolClientHelper.isSneakKeybindHeld(player);
        }
        return player.isCrouching();
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void usefulmod$onUseOn(UseOnContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = ctx.getPlayer();
        if (player == null) {
            return;
        }
        ItemStack stack = ctx.getItemInHand();
        InteractionHand hand = ctx.getHand();
        Level level = ctx.getLevel();

        if (usefulmod$isSneakHeld(player)) {
            if (level.isClientSide) {
                GPSAreaToolClientHelper.openGui(stack, hand, GPSAreaToolItem.getActiveIndex(stack));
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }

        int current = GPSAreaToolItem.getActiveIndex(stack);
        GPSAreaToolItem.setGPSPosAndNotify(player, stack, ctx.getClickedPos(), current);
        player.playSound(ModSounds.CHIRP.get(), 1.0F, 1.5F);
        
        int nextIndex = (current == 0) ? 1 : 0;
        GPSAreaToolItem.setActiveIndex(player, stack, nextIndex);
        
        cir.setReturnValue(InteractionResult.SUCCESS);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void usefulmod$onUse(Level worldIn, Player playerIn, InteractionHand handIn, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack stack = playerIn.getItemInHand(handIn);

        if (usefulmod$isSneakHeld(playerIn)) {
            if (worldIn.isClientSide) {
                GPSAreaToolClientHelper.openGui(stack, handIn, GPSAreaToolItem.getActiveIndex(stack));
            }
            cir.setReturnValue(InteractionResultHolder.success(stack));
            return;
        }

        int current = GPSAreaToolItem.getActiveIndex(stack);
        GPSAreaToolItem.setGPSPosAndNotify(playerIn, stack, BlockPos.containing(playerIn.getEyePosition(1.0F)), current);
        playerIn.playSound(ModSounds.CHIRP.get(), 1.0F, 1.5F);
        
        int nextIndex = (current == 0) ? 1 : 0;
        GPSAreaToolItem.setActiveIndex(playerIn, stack, nextIndex);

        cir.setReturnValue(InteractionResultHolder.success(stack));
    }
}