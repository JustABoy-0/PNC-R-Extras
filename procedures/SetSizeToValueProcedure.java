package net.mcreator.usefulmod.procedures;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.BoolArgumentType;

public class SetSizeToValueProcedure {
	public static void execute(CommandContext<CommandSourceStack> arguments, Entity entity) {
		if (entity == null)
			return;
		if (BoolArgumentType.getBool(arguments, "BigSmall") == true) {
			if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.SCALE))
				_livingEntity1.getAttribute(Attributes.SCALE).setBaseValue(0.01);
			if (entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED))
				_livingEntity2.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.01);
			if (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(Attributes.STEP_HEIGHT))
				_livingEntity3.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.05);
			if (entity instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(Attributes.JUMP_STRENGTH))
				_livingEntity4.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.05);
			if (entity instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(Attributes.GRAVITY))
				_livingEntity5.getAttribute(Attributes.GRAVITY).setBaseValue(0.02);
			if (entity instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(Attributes.SAFE_FALL_DISTANCE))
				_livingEntity6.getAttribute(Attributes.SAFE_FALL_DISTANCE).setBaseValue(0.1);
			if (entity instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(Attributes.FALL_DAMAGE_MULTIPLIER))
				_livingEntity7.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).setBaseValue(50);
		} else {
			if (entity instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(Attributes.SCALE))
				_livingEntity8.getAttribute(Attributes.SCALE).setBaseValue(1);
			if (entity instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED))
				_livingEntity9.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.1);
			if (entity instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(Attributes.STEP_HEIGHT))
				_livingEntity10.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6);
			if (entity instanceof LivingEntity _livingEntity11 && _livingEntity11.getAttributes().hasAttribute(Attributes.JUMP_STRENGTH))
				_livingEntity11.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.42);
			if (entity instanceof LivingEntity _livingEntity12 && _livingEntity12.getAttributes().hasAttribute(Attributes.GRAVITY))
				_livingEntity12.getAttribute(Attributes.GRAVITY).setBaseValue(0.08);
			if (entity instanceof LivingEntity _livingEntity13 && _livingEntity13.getAttributes().hasAttribute(Attributes.SAFE_FALL_DISTANCE))
				_livingEntity13.getAttribute(Attributes.SAFE_FALL_DISTANCE).setBaseValue(3);
			if (entity instanceof LivingEntity _livingEntity14 && _livingEntity14.getAttributes().hasAttribute(Attributes.FALL_DAMAGE_MULTIPLIER))
				_livingEntity14.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).setBaseValue(1);
		}
	}
}