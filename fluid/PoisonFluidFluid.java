package net.mcreator.usefulmod.fluid;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;

import net.mcreator.usefulmod.init.UsefulModModItems;
import net.mcreator.usefulmod.init.UsefulModModFluids;
import net.mcreator.usefulmod.init.UsefulModModFluidTypes;
import net.mcreator.usefulmod.init.UsefulModModBlocks;

public abstract class PoisonFluidFluid extends BaseFlowingFluid {
	public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(() -> UsefulModModFluidTypes.POISON_FLUID_TYPE.get(), () -> UsefulModModFluids.POISON_FLUID.get(), () -> UsefulModModFluids.FLOWING_POISON_FLUID.get())
			.explosionResistance(100f).levelDecreasePerBlock(5).bucket(() -> UsefulModModItems.POISON_FLUID_BUCKET.get()).block(() -> (LiquidBlock) UsefulModModBlocks.POISON_FLUID.get());

	private PoisonFluidFluid() {
		super(PROPERTIES);
	}

	@Override
	public ParticleOptions getDripParticle() {
		return ParticleTypes.ASH;
	}

	public static class Source extends PoisonFluidFluid {
		public int getAmount(FluidState state) {
			return 8;
		}

		public boolean isSource(FluidState state) {
			return true;
		}
	}

	public static class Flowing extends PoisonFluidFluid {
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		public int getAmount(FluidState state) {
			return state.getValue(LEVEL);
		}

		public boolean isSource(FluidState state) {
			return false;
		}
	}
}