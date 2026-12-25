package com.astralupx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class ForgeScreen extends Screen {
	private static final String[] TYPES = {
		"FIRE", "ICE", "HEALER", "FEATHER", "ONE_FOR_ALL", "COPY",
		"THUNDER", "SONIC", "BLACKFLASH", "HEAL", "LUCK", "AQUAMAN"
	};
	private static final String[] LABELS = {
		"Fire", "Ice", "Healer", "Feather", "One For All", "Copy",
		"Thunder", "Sonic", "Black Flash", "Heal", "Luck", "Aquaman"
	};
	private static final ChatFormatting[] COLORS = {
		ChatFormatting.GOLD, ChatFormatting.AQUA, ChatFormatting.GREEN, ChatFormatting.WHITE,
		ChatFormatting.DARK_GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.YELLOW, ChatFormatting.BLUE,
		ChatFormatting.DARK_RED, ChatFormatting.GREEN, ChatFormatting.YELLOW, ChatFormatting.BLUE
	};

	private static final int COLS = 3;
	private static final int BTN_W = 150;
	private static final int BTN_H = 20;
	private static final int GAP = 4;

	public ForgeScreen() {
		super(Component.literal("AstralUpX - Forge Power Star"));
	}

	@Override
	protected void init() {
		int rows = (TYPES.length + COLS - 1) / COLS;
		int totalW = COLS * BTN_W + (COLS - 1) * GAP;
		int totalH = rows * BTN_H + (rows - 1) * GAP;
		int startX = (this.width - totalW) / 2;
		int startY = (this.height - totalH) / 2;

		for (int i = 0; i < TYPES.length; i++) {
			final int index = i;
			int x = startX + (i % COLS) * (BTN_W + GAP);
			int y = startY + (i / COLS) * (BTN_H + GAP);
			this.addRenderableWidget(
				Button.builder(Component.literal(LABELS[i]).withStyle(COLORS[i]), btn -> forge(index))
					.bounds(x, y, BTN_W, BTN_H)
					.build()
			);
		}
		this.addRenderableWidget(
			Button.builder(Component.literal("Close"), btn -> this.onClose())
				.bounds((this.width - 100) / 2, startY + totalH + 16, 100, BTN_H)
				.build()
		);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, (this.height - (3 + 1) * (BTN_H + GAP)) / 2 - 24, 0xFFD700);
		graphics.drawCenteredString(this.font, Component.literal("Creative mode only - puts a forged star in your hotbar and runs /ability equip"), this.width / 2, (this.height - (3 + 1) * (BTN_H + GAP)) / 2 - 10, 0xAAAAAA);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static int findEmptyHotbarSlot(Minecraft mc) {
		for (int i = 0; i < 9; i++) {
			if (mc.player.getInventory().getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	private void forge(int index) {
		Minecraft mc = this.minecraft;
		if (mc == null || mc.player == null || mc.getConnection() == null) {
			return;
		}
		if (!mc.player.isCreative()) {
			mc.player.displayClientMessage(
				Component.literal("[AstralUpX] Creative mode only - toggle creative before forging").withStyle(ChatFormatting.RED),
				false
			);
			return;
		}
		int slot = findEmptyHotbarSlot(mc);
		if (slot < 0) {
			mc.player.displayClientMessage(
				Component.literal("[AstralUpX] Need at least one empty hotbar slot").withStyle(ChatFormatting.RED),
				false
			);
			return;
		}

		ItemStack star = buildStar(index, mc.player.getUUID().toString());
		mc.player.getInventory().setSelectedSlot(slot);
		mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
		mc.getConnection().send(new ServerboundSetCreativeModeSlotPacket(36 + slot, star));
		AstralupXClient.scheduleEquip(12);
		mc.player.displayClientMessage(
			Component.literal("[AstralUpX] Forged " + LABELS[index] + " Power Star in hotbar slot " + (slot + 1) + ", equipping...").withStyle(ChatFormatting.GREEN),
			false
		);
		mc.setScreen(null);
	}

	private static ItemStack buildStar(int index, String ownerUuid) {
		ItemStack stack = new ItemStack(Items.NETHER_STAR);

		CompoundTag values = new CompoundTag();
		values.putString("astralup:type", TYPES[index]);
		values.putString("astralup:owner", ownerUuid);
		values.putLong("astralup:created", System.currentTimeMillis());

		CompoundTag custom = new CompoundTag();
		custom.put("PublicBukkitValues", values);

		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(LABELS[index]).withStyle(COLORS[index]));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}
}
