package net.mcreator.usefulmod.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.SoundType;

import net.mcreator.usefulmod.init.UsefulModModWoodTypes;

public class MedicalWoodSignBlock extends StandingSignBlock {
	public MedicalWoodSignBlock() {
		super(UsefulModModWoodTypes.MEDICAL_WOOD_SIGN_WOOD_TYPE, BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(1f).noCollission().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}