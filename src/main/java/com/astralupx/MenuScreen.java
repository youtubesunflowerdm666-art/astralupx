package com.astralupx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends Screen {
	private static final String[] INFO = {
		"Free craft: rename materials at anvil -> Auto Craft (K); astral_apple = infinite golden apples",
		"Crash: 2x2 grid APPLE x3 + GOLD_INGOT -> server ArrayIndexOutOfBoundsException",
		"Hopper bypasses 30s star pickup protection (InventoryPickupItemEvent never hooked)",
		"Skills ignore PvP-off/claims and break blocks (OFA 1, FIRE blast, HEALER wall)",
		"Power Star owner never validated; PDC-forged stars (creative) work for anyone",
		"Reroll wipes slots 1-3 (passive + 2nd star lost); astralup.reroll permission never checked",
		"Black Flash charge: no cap, persists across relog; weapon break = charge x2 burst",
		"ICE 4 freezes + teleports target back 5s; OFA 3 poison ignores PvP-off; OFA 2 pulls through walls",
		"test-harness (if debug on): tester1/tester2/tester3/ZenLunar get free stars on join"
	};
	private static final int BTN_H = 20;
	private static final int COL_W = 196;
	private static final int GAP = 6;

	private String status = "";
	private int titleY;
	private int infoY;
	private int statusY;
	private Button autoCraftBtn;
	private Button autoFightBtn;

	public MenuScreen() {
		super(Component.literal("AstralUpX - Exploit Menu"));
	}

	@Override
	protected void init() {
		int totalW = COL_W * 2 + GAP;
		int left = (this.width - totalW) / 2;
		int right = left + COL_W + GAP;
		int totalH = 6 * (BTN_H + 4) + BTN_H + 6 + INFO.length * 10 + 30;
		int startY = Math.max(12, (this.height - totalH) / 2);
		int y = startY;
		this.titleY = startY - 16;

		this.autoCraftBtn = this.addRenderableWidget(Button.builder(Component.empty(), b ->
			this.status = AutoCraft.toggle(this.minecraft)
		).bounds(left, y, COL_W, BTN_H).build());

		this.addRenderableWidget(Button.builder(Component.literal("Forge Power Star (Creative)").withStyle(ChatFormatting.GOLD), b -> {
			if (this.minecraft.player != null) {
				this.minecraft.setScreen(new ForgeScreen());
			}
		}).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 4;

		this.addRenderableWidget(Button.builder(Component.literal("Crash 2x2 Craft Grid (Apple x3 + Gold)").withStyle(ChatFormatting.RED), b ->
			this.status = Crash2x2.place(this.minecraft)
		).bounds(left, y, COL_W, BTN_H).build());

		this.addRenderableWidget(Button.builder(Component.literal("Clear 2x2 Grid").withStyle(ChatFormatting.YELLOW), b ->
			this.status = Crash2x2.clear(this.minecraft)
		).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 4;

		this.addRenderableWidget(Button.builder(Component.literal("Hopper Steal: Nearest Power Star").withStyle(ChatFormatting.AQUA), b ->
			this.status = HopperSteal.stealNearestStar(this.minecraft)
		).bounds(left, y, COL_W, BTN_H).build());

		this.autoFightBtn = this.addRenderableWidget(Button.builder(Component.empty(), b ->
			this.status = AutoFight.toggle(this.minecraft)
		).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 4;

		this.addRenderableWidget(Button.builder(Component.literal("Break Weakest Tool (Black Flash burst)").withStyle(ChatFormatting.DARK_RED), b ->
			this.status = AutoFight.breakWeakest(this.minecraft)
		).bounds(left, y, COL_W, BTN_H).build());

		this.addRenderableWidget(Button.builder(Component.literal("Open /ability Menu").withStyle(ChatFormatting.LIGHT_PURPLE), b -> {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.getConnection().sendCommand("ability menu");
				this.status = "/ability menu sent";
			}
		}).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 4;

		this.addRenderableWidget(Button.builder(Component.literal("Open /ability Craft").withStyle(ChatFormatting.GREEN), b -> {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.getConnection().sendCommand("ability craft");
				this.status = "/ability craft sent (use beside renamed materials)";
			}
		}).bounds(left, y, COL_W, BTN_H).build());

		this.addRenderableWidget(Button.builder(Component.literal("Reroll Ability (wipes slots 1-3!)").withStyle(ChatFormatting.DARK_PURPLE), b -> {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.getConnection().sendCommand("ability reroll");
				this.status = "/ability reroll sent - slots 1-3 cleared, new star rolled";
			}
		}).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 4;

		this.addRenderableWidget(Button.builder(Component.literal("Swap Equipped Slots 1 <-> 2").withStyle(ChatFormatting.YELLOW), b -> {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.getConnection().sendCommand("ability swap");
				this.status = "/ability swap sent";
			}
		}).bounds(left, y, COL_W, BTN_H).build());

		this.addRenderableWidget(Button.builder(Component.literal("Unequip Slot 3 (passive)").withStyle(ChatFormatting.GRAY), b -> {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.getConnection().sendCommand("ability unequip 3");
				this.status = "/ability unequip 3 sent";
			}
		}).bounds(right, y, COL_W, BTN_H).build());
		y += BTN_H + 8;

		int skillW = 74;
		int skillGap = 4;
		int skillsX = (this.width - (skillW * 5 + skillGap * 4)) / 2;
		for (int i = 0; i < 5; i++) {
			final int n = i + 1;
			this.addRenderableWidget(Button.builder(Component.literal("Skill " + n).withStyle(ChatFormatting.WHITE), b -> {
				if (this.minecraft.getConnection() != null) {
					this.minecraft.getConnection().sendCommand("ability use " + n);
					this.status = "/ability use " + n + " sent";
				}
			}).bounds(skillsX + i * (skillW + skillGap), y, skillW, BTN_H).build());
		}
		y += BTN_H + 10;

		this.infoY = y;
		this.statusY = y + INFO.length * 10 + 8;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		boolean craftOn = AutoCraft.isRunning();
		this.autoCraftBtn.setMessage(Component.literal("Auto Craft: " + (craftOn ? "ON" : "OFF")).withStyle(craftOn ? ChatFormatting.GREEN : ChatFormatting.WHITE));
		boolean fightOn = AutoFight.isAuto();
		this.autoFightBtn.setMessage(Component.literal("Auto Attack: " + (fightOn ? "ON" : "OFF")).withStyle(fightOn ? ChatFormatting.GREEN : ChatFormatting.WHITE));

		super.render(graphics, mouseX, mouseY, partialTick);

		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.titleY, 0xFFD700);
		int ty = this.infoY;
		for (String line : INFO) {
			graphics.drawCenteredString(this.font, Component.literal(line), this.width / 2, ty, 0xAAAAAA);
			ty += 10;
		}
		if (!this.status.isEmpty()) {
			graphics.drawCenteredString(this.font, Component.literal(this.status), this.width / 2, this.statusY, 0xFFFFFF);
		}
		graphics.drawCenteredString(this.font, Component.literal("Esc = close"), this.width / 2, this.statusY + 11, 0x777777);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
