package com.astralupx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class HopperSteal {
	private HopperSteal() {
	}

	public static String stealNearestStar(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null) {
			return "";
		}
		ItemEntity star = null;
		double best = Double.MAX_VALUE;
		for (Entity e : mc.level.getEntities(p, p.getBoundingBox().inflate(6.0), ent -> ent instanceof ItemEntity ie && ie.isAlive() && isStar(ie.getItem()))) {
			double d = p.distanceToSqr(e);
			if (d < best) {
				best = d;
				star = (ItemEntity) e;
			}
		}
		if (star == null) {
			return Feedback.send(mc, "no dropped Power Star within 6 blocks", ChatFormatting.RED);
		}
		int hopperSlot = -1;
		for (int i = 0; i < 9; i++) {
			if (p.getInventory().getItem(i).is(Items.HOPPER)) {
				hopperSlot = i;
				break;
			}
		}
		if (hopperSlot < 0) {
			return Feedback.send(mc, "no Hopper in hotbar", ChatFormatting.RED);
		}
		BlockPos cell = star.blockPosition();
		BlockState cellState = mc.level.getBlockState(cell);
		if (!cellState.isAir() && !cellState.canBeReplaced()) {
			cell = cell.above();
			if (!mc.level.getBlockState(cell).isAir()) {
				return Feedback.send(mc, "no space to place a hopper at the star", ChatFormatting.RED);
			}
		}
		BlockPos ground = cell.below();
		for (int i = 0; i < 5; i++) {
			BlockState state = mc.level.getBlockState(ground);
			if (!state.isAir() && !state.canBeReplaced()) {
				break;
			}
			ground = ground.below();
		}
		Vec3 hit = new Vec3(ground.getX() + 0.5, ground.getY() + 1.0, ground.getZ() + 0.5);
		if (p.getEyePosition().distanceTo(hit) > 4.5) {
			return Feedback.send(mc, "star is out of reach for placing a hopper - move closer", ChatFormatting.RED);
		}
		int prev = p.getInventory().getSelectedSlot();
		p.getInventory().setSelectedSlot(hopperSlot);
		mc.getConnection().send(new ServerboundSetCarriedItemPacket(hopperSlot));
		mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, ground, false));
		p.getInventory().setSelectedSlot(prev);
		mc.getConnection().send(new ServerboundSetCarriedItemPacket(prev));
		return Feedback.send(mc, "hopper placed at the star - it will be sucked in (bypasses pickup protection)", ChatFormatting.GREEN);
	}

	private static boolean isStar(ItemStack stack) {
		return !stack.isEmpty() && stack.is(Items.NETHER_STAR);
	}
}
