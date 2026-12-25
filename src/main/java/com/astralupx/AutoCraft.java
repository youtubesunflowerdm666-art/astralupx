package com.astralupx;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

public final class AutoCraft {
	private static final int[] LIST_SLOTS = {
		10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25,
		28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43
	};
	private static final int BACK_SLOT = 45;
	private static final int NEXT_SLOT = 53;
	private static final int HEADER_SLOT = 4;
	private static final int RESULT_SLOT = 24;

	private enum Phase { IDLE, OPENING, LIST, WAIT_DETAIL, DETAIL, WAIT_RESULT, WAIT_BACK, WAIT_PAGE }

	private static Phase phase = Phase.IDLE;
	private static int timer;
	private static int idx;
	private static int refMenuId = -1;
	private static int crafted;

	private AutoCraft() {
	}

	public static boolean isRunning() {
		return phase != Phase.IDLE;
	}

	public static String toggle(Minecraft mc) {
		if (phase != Phase.IDLE) {
			String msg = "Auto craft stopped (" + crafted + " crafted)";
			stop(mc, msg);
			return msg;
		}
		if (mc.player == null || mc.getConnection() == null) {
			return "";
		}
		phase = Phase.OPENING;
		timer = 60;
		idx = 0;
		crafted = 0;
		String msg = "Auto craft: opening /ability craft ...";
		status(mc, msg, ChatFormatting.AQUA);
		mc.getConnection().sendCommand("ability craft");
		return msg;
	}

	public static void tick(Minecraft mc) {
		if (phase == Phase.IDLE) {
			return;
		}
		if (mc.player == null || mc.level == null || mc.getConnection() == null) {
			phase = Phase.IDLE;
			return;
		}
		if (timer > 0) {
			timer--;
		}

		switch (phase) {
			case OPENING -> {
				if (listScreen(mc) != null) {
					phase = Phase.LIST;
					idx = 0;
				} else if (timer <= 0) {
					stop(mc, "Auto craft: craft menu did not open");
				}
			}
			case LIST -> tickList(mc);
			case WAIT_DETAIL -> {
				ContainerCtx ctx = container(mc);
				if (ctx == null) {
					if (timer <= 0) {
						stop(mc, "Auto craft: menu closed (" + crafted + " crafted)");
					}
					return;
				}
				if (ctx.menu().containerId != refMenuId) {
					if (isListTitle(ctx)) {
						phase = Phase.LIST;
					} else {
						phase = Phase.DETAIL;
						timer = 0;
					}
				} else if (timer <= 0) {
					stop(mc, "Auto craft: detail screen did not open");
				}
			}
			case DETAIL -> tickDetail(mc);
			case WAIT_RESULT -> {
				ContainerCtx ctx = container(mc);
				if (ctx == null) {
					stop(mc, "Auto craft: menu closed (" + crafted + " crafted)");
					return;
				}
				if (ctx.menu().containerId != refMenuId) {
					crafted++;
					if (isListTitle(ctx)) {
						phase = Phase.LIST;
					} else {
						phase = Phase.DETAIL;
						timer = 0;
					}
				} else if (timer <= 0) {
					click(mc, ctx.menu().containerId, BACK_SLOT);
					refMenuId = ctx.menu().containerId;
					phase = Phase.WAIT_BACK;
					timer = 40;
				}
			}
			case WAIT_BACK, WAIT_PAGE -> {
				ContainerCtx ctx = container(mc);
				if (ctx == null) {
					if (timer <= 0) {
						stop(mc, "Auto craft: menu closed (" + crafted + " crafted)");
					}
					return;
				}
				if (ctx.menu().containerId != refMenuId) {
					if (phase == Phase.WAIT_PAGE) {
						idx = 0;
					}
					if (isListTitle(ctx)) {
						phase = Phase.LIST;
					} else {
						phase = Phase.DETAIL;
						timer = 0;
					}
				} else if (timer <= 0) {
					stop(mc, phase == Phase.WAIT_PAGE ? "Auto craft: page turn timed out" : "Auto craft: back to list timed out");
				}
			}
			default -> {
			}
		}
	}

	private static void tickList(Minecraft mc) {
		ContainerCtx ctx = listScreen(mc);
		if (ctx == null) {
			if (container(mc) == null) {
				stop(mc, "Auto craft: craft menu closed (" + crafted + " crafted)");
			} else {
				phase = Phase.DETAIL;
				timer = 0;
			}
			return;
		}
		AbstractContainerMenu menu = ctx.menu();
		while (idx < LIST_SLOTS.length) {
			int slot = LIST_SLOTS[idx];
			idx++;
			ItemStack stack = menu.getSlot(slot).getItem();
			if (stack.getItem() == Items.NETHER_STAR) {
				click(mc, menu.containerId, slot);
				refMenuId = menu.containerId;
				phase = Phase.WAIT_DETAIL;
				timer = 40;
				return;
			}
		}
		ItemStack next = menu.getSlot(NEXT_SLOT).getItem();
		if (next.getItem() == Items.SPECTRAL_ARROW) {
			click(mc, menu.containerId, NEXT_SLOT);
			refMenuId = menu.containerId;
			phase = Phase.WAIT_PAGE;
			timer = 40;
		} else {
			stop(mc, "Auto craft done: " + crafted + " star(s) crafted");
		}
	}

	private static void tickDetail(Minecraft mc) {
		ContainerCtx ctx = container(mc);
		if (ctx == null) {
			stop(mc, "Auto craft: menu closed (" + crafted + " crafted)");
			return;
		}
		AbstractContainerMenu menu = ctx.menu();
		ItemStack header = menu.getSlot(HEADER_SLOT).getItem();
		if (limitReached(header)) {
			click(mc, menu.containerId, BACK_SLOT);
			refMenuId = menu.containerId;
			phase = Phase.WAIT_BACK;
			timer = 40;
			return;
		}
		click(mc, menu.containerId, RESULT_SLOT);
		refMenuId = menu.containerId;
		phase = Phase.WAIT_RESULT;
		timer = 30;
	}

	private static boolean limitReached(ItemStack header) {
		if (header.isEmpty()) {
			return false;
		}
		ItemLore lore = header.get(DataComponents.LORE);
		if (lore == null) {
			return false;
		}
		StringBuilder sb = new StringBuilder();
		for (Component line : lore.lines()) {
			sb.append(line.getString()).append('\n');
		}
		String text = sb.toString().toLowerCase(Locale.ROOT);
		return text.contains("server limit reached") || text.contains("craftable: 0/");
	}

	private static void click(Minecraft mc, int containerId, int slot) {
		if (mc.gameMode == null || mc.player == null) {
			return;
		}
		mc.gameMode.handleInventoryMouseClick(containerId, slot, 0, ClickType.PICKUP, mc.player);
	}

	private record ContainerCtx(AbstractContainerScreen<?> screen, AbstractContainerMenu menu) {
	}

	private static ContainerCtx container(Minecraft mc) {
		if (mc.screen instanceof AbstractContainerScreen<?> acs) {
			return new ContainerCtx(acs, acs.getMenu());
		}
		return null;
	}

	private static ContainerCtx listScreen(Minecraft mc) {
		ContainerCtx ctx = container(mc);
		if (ctx != null && isListTitle(ctx)) {
			return ctx;
		}
		return null;
	}

	private static boolean isListTitle(ContainerCtx ctx) {
		return ctx.screen().getTitle().getString().toUpperCase(Locale.ROOT).contains("ASTRAL CRAFT");
	}

	private static void stop(Minecraft mc, String message) {
		phase = Phase.IDLE;
		timer = 0;
		idx = 0;
		status(mc, message, ChatFormatting.GRAY);
	}

	private static void status(Minecraft mc, String message, ChatFormatting color) {
		if (mc.player != null) {
			mc.player.displayClientMessage(
				Component.literal("[AstralUpX] ").withStyle(ChatFormatting.AQUA)
					.append(Component.literal(message).withStyle(color)),
				false
			);
		}
	}
}
