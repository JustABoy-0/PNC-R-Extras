package net.mcreator.usefulmod.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.mcreator.usefulmod.network.UsefulModModVariables;
import net.mcreator.usefulmod.init.UsefulModModItems;

public class TillOnBlockRightclickedProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == UsefulModModItems.MONEY_BILL.get() && new ItemStack(UsefulModModItems.MONEY_BILL.get()).getCount() >= 1) {
			new ItemStack(UsefulModModItems.MONEY_BILL.get()).shrink(1);
			UsefulModModVariables.WorldVariables.get(world).moneyInTill = UsefulModModVariables.WorldVariables.get(world).moneyInTill + 1;
			UsefulModModVariables.WorldVariables.get(world).markSyncDirty();
		}
	}
}