package net.mcreator.usefulmod.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;

public class BsdfbnvbnxfnsedncvbdhxbfehsmnfendfeProjectileHitsLivingEntityProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (Mth.nextDouble(RandomSource.create(), 0, 100) == 0) {
			entity.hurt(new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 10);
		}
	}
}