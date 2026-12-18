package net.mcreator.usefulmod.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class BlockOfLumpsBlock extends Block {
	public BlockOfLumpsBlock() {
		super(BlockBehaviour.Properties.of().strength(1f, 10f));
	}
}