package net.mcreator.usefulmod.procedures;

import net.minecraft.world.entity.Entity;

public class MoneyBarOverlayBGTextureDisplayOverlayIngameProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		boolean isnotjab = false;
		if ((entity.getStringUUID()).equals("9a6ea49e-9fa8-3092-8550-3da279c3a23c")) {
			isnotjab = false;
		}
		return isnotjab;
	}
}