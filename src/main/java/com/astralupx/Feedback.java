package com.astralupx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Feedback {
	private Feedback() {
	}

	public static String send(Minecraft mc, String text, ChatFormatting color) {
		if (mc != null && mc.player != null) {
			mc.player.displayClientMessage(
				Component.literal("[AstralUpX] ").withStyle(ChatFormatting.AQUA)
					.append(Component.literal(text).withStyle(color)),
				false
			);
		}
		return text;
	}
}
