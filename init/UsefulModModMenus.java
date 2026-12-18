/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.usefulmod.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.Minecraft;

import net.mcreator.usefulmod.world.inventory.PinboardGUIMenu;
import net.mcreator.usefulmod.world.inventory.HjgcMenu;
import net.mcreator.usefulmod.world.inventory.AgentControlCenterGUIMenu;
import net.mcreator.usefulmod.network.MenuStateUpdateMessage;
import net.mcreator.usefulmod.UsefulModMod;

import java.util.Map;

public class UsefulModModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, UsefulModMod.MODID);
	public static final DeferredHolder<MenuType<?>, MenuType<PinboardGUIMenu>> PINBOARD_GUI = REGISTRY.register("pinboard_gui", () -> IMenuTypeExtension.create(PinboardGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<AgentControlCenterGUIMenu>> AGENT_CONTROL_CENTER_GUI = REGISTRY.register("agent_control_center_gui", () -> IMenuTypeExtension.create(AgentControlCenterGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<HjgcMenu>> HJGC = REGISTRY.register("hjgc", () -> IMenuTypeExtension.create(HjgcMenu::new));

	public interface MenuAccessor {
		Map<String, Object> getMenuState();

		Map<Integer, Slot> getSlots();

		default void sendMenuStateUpdate(Player player, int elementType, String name, Object elementState, boolean needClientUpdate) {
			getMenuState().put(elementType + ":" + name, elementState);
			if (player instanceof ServerPlayer serverPlayer) {
				PacketDistributor.sendToPlayer(serverPlayer, new MenuStateUpdateMessage(elementType, name, elementState));
			} else if (player.level().isClientSide) {
				if (Minecraft.getInstance().screen instanceof UsefulModModScreens.ScreenAccessor accessor && needClientUpdate)
					accessor.updateMenuState(elementType, name, elementState);
				PacketDistributor.sendToServer(new MenuStateUpdateMessage(elementType, name, elementState));
			}
		}

		default <T> T getMenuState(int elementType, String name, T defaultValue) {
			try {
				return (T) getMenuState().getOrDefault(elementType + ":" + name, defaultValue);
			} catch (ClassCastException e) {
				return defaultValue;
			}
		}
	}
}