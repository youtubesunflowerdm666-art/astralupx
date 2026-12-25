package com.astralupx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class AutoFight {
	private static boolean auto;
	private static int timer;

	private AutoFight() {
	}

	public static boolean isAuto() {
		return auto;
	}

	public static String toggle(Minecraft mc) {
		auto = !auto;
		timer = 0;
		return Feedback.send(mc, auto
			? "auto attack ON - hitting nearest target every 14 ticks (Black Flash charge farm)"
			: "auto attack OFF", auto ? ChatFormatting.GREEN : ChatFormatting.GRAY);
	}

	public static void tick(Minecraft mc) {
		if (!auto) {
			return;
		}
		if (mc.player == null || mc.level == null || mc.gameMode == null) {
			auto = false;
			return;
		}
		if (mc.player.isSpectator()) {
			return;
		}
		if (timer > 0) {
			timer--;
			return;
		}
		LivingEntity target = nearestTarget(mc, 3.0);
		if (target == null) {
			return;
		}
		mc.gameMode.attack(mc.player, target);
		mc.player.swing(InteractionHand.MAIN_HAND);
		timer = 14;
	}

	public static String breakWeakest(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null) {
			return "";
		}
		if (p.isSpectator()) {
			return "";
		}
		int slot = -1;
		int lowest = Integer.MAX_VALUE;
		String name = "";
		for (int i = 0; i < 9; i++) {
			ItemStack stack = p.getInventory().getItem(i);
			if (stack.isEmpty() || !stack.isDamageableItem()) {
				continue;
			}
			int remaining = stack.getMaxDamage() - stack.getDamageValue();
			if (remaining > 0 && remaining < lowest) {
				lowest = remaining;
				slot = i;
				name = stack.getHoverName().getString();
			}
		}
		if (slot < 0) {
			return Feedback.send(mc, "no damageable tool/weapon in hotbar", ChatFormatting.RED);
		}
		LivingEntity target = nearestTarget(mc, 3.0);
		if (target == null) {
			return Feedback.send(mc, "no target within 3 blocks", ChatFormatting.RED);
		}
		p.getInventory().setSelectedSlot(slot);
		mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
		mc.gameMode.attack(p, target);
		p.swing(InteractionHand.MAIN_HAND);
		return Feedback.send(mc, "attacked with " + name + " (" + lowest + " durability left) - if it breaks, Black Flash charge burst fires", ChatFormatting.GREEN);
	}

	private static LivingEntity nearestTarget(Minecraft mc, double range) {
		LivingEntity best = null;
		double bestD = range * range;
		for (Entity e : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(range), ent ->
			ent instanceof LivingEntity le && le.isAlive() && ent != mc.player && !(ent instanceof ArmorStand)
				&& !(ent instanceof Player pl && (pl.isCreative() || pl.isSpectator())))) {
			double d = mc.player.distanceToSqr(e);
			if (d <= bestD) {
				bestD = d;
				best = (LivingEntity) e;
			}
		}
		return best;
	}
}
