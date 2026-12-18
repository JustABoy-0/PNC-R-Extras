package net.mcreator.usefulmod.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class WeirdOreBlock extends Block {
	public WeirdOreBlock() {
		super(BlockBehaviour.Properties.of().strength(1.5f, 10f).requiresCorrectToolForDrops());
	}
}