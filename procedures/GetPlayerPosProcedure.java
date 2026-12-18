package net.mcreator.usefulmod.procedures;

import net.neoforged.neoforge.server.ServerLifecycleHooks;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;

public class GetPlayerPosProcedure {
	public static String execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return "";
		return "X: " + new java.text.DecimalFormat("#####.#").format(entity.getX()) + ", Y: " + new java.text.DecimalFormat("#####.#").format(entity.getY()) + ", Z: " + new java.text.DecimalFormat("#####.#").format(entity.getZ()) + "  "
				+ ("Rain:" + world.getLevelData().isRaining()) + (" Thunder:" + world.getLevelData().isThundering()) + (" Day:" + (world instanceof Level _lvl5 && _lvl5.isDay()))
				+ (" Players:" + (world.isClientSide() ? Minecraft.getInstance().getConnection().getOnlinePlayers().size() : ServerLifecycleHooks.getCurrentServer().getPlayerCount()))
				+ (" Item:" + (entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY));
	}
}