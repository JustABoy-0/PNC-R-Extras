package net.mcreator.usefulmod.client;

import me.desht.pneumaticcraft.client.gui.GPSAreaToolScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GPSAreaToolClientHelper {

    public static boolean isSneakKeybindHeld(Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null && mc.player == player) {
            return mc.options.keyShift.isDown() || player.isCrouching();
        }
        return player.isCrouching();
    }

    public static void openGui(ItemStack stack, InteractionHand hand, int index) {
        Minecraft.getInstance().execute(() -> {
            GPSAreaToolScreen.showGUI(stack, hand, index);
        });
    }
}