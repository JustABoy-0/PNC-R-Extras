package net.mcreator.usefulmod.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.usefulmod.network.UsefulModModVariables;
import net.mcreator.usefulmod.init.UsefulModModMenus;

public class PinboardGUIThisGUIIsClosedProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		UsefulModModVariables.MapVariables.get(world).PinboardTextString = (entity instanceof Player _entity0 && _entity0.containerMenu instanceof UsefulModModMenus.MenuAccessor _menu0) ? _menu0.getMenuState(0, "PinboardTwxt", "") : "";
		UsefulModModVariables.MapVariables.get(world).markSyncDirty();
	}
}