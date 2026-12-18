package net.mcreator.usefulmod.client.renderer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.mcreator.usefulmod.entity.AgentEntity;
import net.mcreator.usefulmod.client.model.ModelCustomModel;

public class AgentRenderer extends MobRenderer<AgentEntity, ModelCustomModel<AgentEntity>> {
	private final ResourceLocation entityTexture = ResourceLocation.parse("useful_mod:textures/entities/agent.png");

	public AgentRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelCustomModel<AgentEntity>(context.bakeLayer(ModelCustomModel.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public ResourceLocation getTextureLocation(AgentEntity entity) {
		return entityTexture;
	}
}