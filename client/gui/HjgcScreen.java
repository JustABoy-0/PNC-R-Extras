package net.mcreator.usefulmod.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;

import net.mcreator.usefulmod.world.inventory.HjgcMenu;
import net.mcreator.usefulmod.init.UsefulModModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class HjgcScreen extends AbstractContainerScreen<HjgcMenu> implements UsefulModModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private EditBox tickRateAmount;
	private static final ResourceLocation BACKGROUND = ResourceLocation.parse("useful_mod:textures/screens/hjgc.png");

	public HjgcScreen(HjgcMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 100;
		this.imageHeight = 25;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		if (elementType == 0 && elementState instanceof String stringState) {
			if (name.equals("tickRateAmount"))
				tickRateAmount.setValue(stringState);
		}
		menuStateUpdateActive = false;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		tickRateAmount.render(guiGraphics, mouseX, mouseY, partialTicks);
		this.renderTooltip(guiGraphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
		RenderSystem.disableBlend();
	}

	@Override
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		if (tickRateAmount.isFocused())
			return tickRateAmount.keyPressed(key, b, c);
		return super.keyPressed(key, b, c);
	}

	@Override
	public void resize(Minecraft minecraft, int width, int height) {
		String tickRateAmountValue = tickRateAmount.getValue();
		super.resize(minecraft, width, height);
		tickRateAmount.setValue(tickRateAmountValue);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
	}

	@Override
	public void init() {
		super.init();
		tickRateAmount = new EditBox(this.font, this.leftPos + 4, this.topPos + 3, 91, 18, Component.translatable("gui.useful_mod.hjgc.tickRateAmount"));
		tickRateAmount.setMaxLength(8192);
		tickRateAmount.setResponder(content -> {
			if (!menuStateUpdateActive)
				menu.sendMenuStateUpdate(entity, 0, "tickRateAmount", content, false);
		});
		tickRateAmount.setHint(Component.translatable("gui.useful_mod.hjgc.tickRateAmount"));
		this.addWidget(this.tickRateAmount);
	}
}