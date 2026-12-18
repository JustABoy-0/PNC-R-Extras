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

import net.mcreator.usefulmod.world.inventory.PinboardGUIMenu;
import net.mcreator.usefulmod.init.UsefulModModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class PinboardGUIScreen extends AbstractContainerScreen<PinboardGUIMenu> implements UsefulModModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private EditBox PinboardTwxt;
	private static final ResourceLocation BACKGROUND = ResourceLocation.parse("useful_mod:textures/screens/pinboard_gui.png");

	public PinboardGUIScreen(PinboardGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 90;
		this.imageHeight = 64;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		if (elementType == 0 && elementState instanceof String stringState) {
			if (name.equals("PinboardTwxt"))
				PinboardTwxt.setValue(stringState);
		}
		menuStateUpdateActive = false;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		PinboardTwxt.render(guiGraphics, mouseX, mouseY, partialTicks);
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
		if (PinboardTwxt.isFocused())
			return PinboardTwxt.keyPressed(key, b, c);
		return super.keyPressed(key, b, c);
	}

	@Override
	public void resize(Minecraft minecraft, int width, int height) {
		String PinboardTwxtValue = PinboardTwxt.getValue();
		super.resize(minecraft, width, height);
		PinboardTwxt.setValue(PinboardTwxtValue);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		guiGraphics.drawString(this.font, Component.translatable("gui.useful_mod.pinboard_gui.label_pinboard_text"), 7, 23, -12829636, false);
	}

	@Override
	public void init() {
		super.init();
		PinboardTwxt = new EditBox(this.font, this.leftPos + 4, this.topPos + 4, 81, 18, Component.translatable("gui.useful_mod.pinboard_gui.PinboardTwxt"));
		PinboardTwxt.setMaxLength(8192);
		PinboardTwxt.setResponder(content -> {
			if (!menuStateUpdateActive)
				menu.sendMenuStateUpdate(entity, 0, "PinboardTwxt", content, false);
		});
		this.addWidget(this.PinboardTwxt);
	}
}