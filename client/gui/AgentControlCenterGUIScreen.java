package net.mcreator.usefulmod.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;

import net.mcreator.usefulmod.world.inventory.AgentControlCenterGUIMenu;
import net.mcreator.usefulmod.init.UsefulModModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class AgentControlCenterGUIScreen extends AbstractContainerScreen<AgentControlCenterGUIMenu> implements UsefulModModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private Button button_fw;
	private Button button_bw;
	private Button button_l;
	private Button button_r;
	private Button button_up;
	private Button button_dn;
	private Button button_tr;
	private Button button_tl;
	private Button button_mf;
	private Button button_ml;
	private Button button_mr;
	private Button button_mb;
	private Button button_mu;
	private Button button_md;
	private Button button_t;
	private Button button_a;
	private Button button_if;
	private Button button_id;
	private Button button_iu;
	private Button button_use;
	private Button button_d;
	private Button button_pk;
	private Button button_d1;
	private Button button_d2;
	private Button button_d3;
	private Button button_d4;
	private Button button_d5;
	private Button button_d6;
	private Button button_d7;
	private Button button_d8;
	private static final ResourceLocation BACKGROUND = ResourceLocation.parse("useful_mod:textures/screens/agent_control_center_gui.png");

	public AgentControlCenterGUIScreen(AgentControlCenterGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 176;
		this.imageHeight = 240;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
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
		return super.keyPressed(key, b, c);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
	}

	@Override
	public void init() {
		super.init();
		button_fw = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_fw"), e -> {
		}).bounds(this.leftPos + 33, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_fw);
		button_bw = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_bw"), e -> {
		}).bounds(this.leftPos + 33, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_bw);
		button_l = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_l"), e -> {
		}).bounds(this.leftPos + 15, this.topPos + 26, 18, 20).build();
		this.addRenderableWidget(button_l);
		button_r = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_r"), e -> {
		}).bounds(this.leftPos + 51, this.topPos + 26, 18, 20).build();
		this.addRenderableWidget(button_r);
		button_up = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_up"), e -> {
		}).bounds(this.leftPos + 51, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_up);
		button_dn = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_dn"), e -> {
		}).bounds(this.leftPos + 51, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_dn);
		button_tr = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_tr"), e -> {
		}).bounds(this.leftPos + 15, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_tr);
		button_tl = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_tl"), e -> {
		}).bounds(this.leftPos + 15, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_tl);
		button_mf = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_mf"), e -> {
		}).bounds(this.leftPos + 96, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_mf);
		button_ml = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_ml"), e -> {
		}).bounds(this.leftPos + 78, this.topPos + 26, 18, 20).build();
		this.addRenderableWidget(button_ml);
		button_mr = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_mr"), e -> {
		}).bounds(this.leftPos + 114, this.topPos + 26, 18, 20).build();
		this.addRenderableWidget(button_mr);
		button_mb = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_mb"), e -> {
		}).bounds(this.leftPos + 96, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_mb);
		button_mu = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_mu"), e -> {
		}).bounds(this.leftPos + 114, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_mu);
		button_md = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_md"), e -> {
		}).bounds(this.leftPos + 114, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_md);
		button_t = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_t"), e -> {
		}).bounds(this.leftPos + 78, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_t);
		button_a = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_a"), e -> {
		}).bounds(this.leftPos + 78, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_a);
		button_if = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_if"), e -> {
		}).bounds(this.leftPos + 141, this.topPos + 26, 18, 20).build();
		this.addRenderableWidget(button_if);
		button_id = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_id"), e -> {
		}).bounds(this.leftPos + 141, this.topPos + 44, 18, 20).build();
		this.addRenderableWidget(button_id);
		button_iu = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_iu"), e -> {
		}).bounds(this.leftPos + 141, this.topPos + 8, 18, 20).build();
		this.addRenderableWidget(button_iu);
		button_use = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_use"), e -> {
		}).bounds(this.leftPos + 15, this.topPos + 71, 36, 20).build();
		this.addRenderableWidget(button_use);
		button_d = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d"), e -> {
		}).bounds(this.leftPos + 69, this.topPos + 71, 36, 20).build();
		this.addRenderableWidget(button_d);
		button_pk = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_pk"), e -> {
		}).bounds(this.leftPos + 123, this.topPos + 71, 36, 20).build();
		this.addRenderableWidget(button_pk);
		button_d1 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d1"), e -> {
		}).bounds(this.leftPos + 15, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d1);
		button_d2 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d2"), e -> {
		}).bounds(this.leftPos + 33, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d2);
		button_d3 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d3"), e -> {
		}).bounds(this.leftPos + 51, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d3);
		button_d4 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d4"), e -> {
		}).bounds(this.leftPos + 69, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d4);
		button_d5 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d5"), e -> {
		}).bounds(this.leftPos + 87, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d5);
		button_d6 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d6"), e -> {
		}).bounds(this.leftPos + 105, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d6);
		button_d7 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d7"), e -> {
		}).bounds(this.leftPos + 123, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d7);
		button_d8 = Button.builder(Component.translatable("gui.useful_mod.agent_control_center_gui.button_d8"), e -> {
		}).bounds(this.leftPos + 141, this.topPos + 98, 18, 20).build();
		this.addRenderableWidget(button_d8);
	}
}