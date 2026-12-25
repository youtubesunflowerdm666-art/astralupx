package com.astralupx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public final class AstralupXClient implements ClientModInitializer {
	private static KeyMapping keyAutoCraft;
	private static KeyMapping keyMenu;
	private static int pendingEquip;

	@Override
	public void onInitializeClient() {
		keyAutoCraft = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.astralupx.autocraft", InputConstants.KEY_K, KeyMapping.Category.MISC)
		);
		keyMenu = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.astralupx.forge", InputConstants.KEY_J, KeyMapping.Category.MISC)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyAutoCraft.consumeClick()) {
				AutoCraft.toggle(client);
			}
			while (keyMenu.consumeClick()) {
				if (client.player != null) {
					client.setScreen(new MenuScreen());
				}
			}
			AutoCraft.tick(client);
			AutoFight.tick(client);
			if (pendingEquip > 0 && --pendingEquip == 0) {
				if (client.player != null && client.getConnection() != null) {
					client.getConnection().sendCommand("ability equip");
				}
			}
		});
	}

	public static void scheduleEquip(int ticks) {
		pendingEquip = ticks;
	}
}
