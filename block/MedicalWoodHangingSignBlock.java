package net.mcreator.usefulmod.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.CeilingHangingSignBlock;

import net.mcreator.usefulmod.init.UsefulModModWoodTypes;

public class MedicalWoodHangingSignBlock extends CeilingHangingSignBlock {
	public MedicalWoodHangingSignBlock() {
		super(UsefulModModWoodTypes.MEDICAL_WOOD_HANGING_SIGN_WOOD_TYPE, BlockBehaviour.Properties.of().sound(SoundType.HANGING_SIGN).strength(1f).noCollission().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}