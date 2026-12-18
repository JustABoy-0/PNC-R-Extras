package net.mcreator.usefulmod.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.SoundType;

import net.mcreator.usefulmod.init.UsefulModModWoodTypes;
import net.mcreator.usefulmod.init.UsefulModModBlocks;

public class MedicalWoodWallHangingSignBlock extends WallHangingSignBlock {
	public MedicalWoodWallHangingSignBlock() {
		super(UsefulModModWoodTypes.MEDICAL_WOOD_HANGING_SIGN_WOOD_TYPE,
				BlockBehaviour.Properties.of().sound(SoundType.HANGING_SIGN).strength(1f).noCollission().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn().dropsLike(UsefulModModBlocks.MEDICAL_WOOD_HANGING_SIGN.get()));
	}
}