package net.mcreator.usefulmod.procedures;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.level.LevelAccessor;

import net.mcreator.usefulmod.network.UsefulModModVariables;

import javax.annotation.Nullable;

@EventBusSubscriber
public class PinboardTextSourceProcedure {
	@SubscribeEvent
	public static void onWorldTick(LevelTickEvent.Post event) {
		execute(event, event.getLevel());
	}

	public static String execute(LevelAccessor world) {
		return execute(null, world);
	}

	private static String execute(@Nullable Event event, LevelAccessor world) {
		String result = "";
		if ((UsefulModModVariables.MapVariables.get(world).PinboardTextString).equals("")) {
			result = "Press 'T' to set text";
		} else {
			result = UsefulModModVariables.MapVariables.get(world).PinboardTextString;
		}
		return result;
	}
}