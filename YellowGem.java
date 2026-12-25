package de.mysticgems.gem;

import de.mysticgems.ModContent;
import de.mysticgems.MysticGems;
import de.mysticgems.data.Config;
import de.mysticgems.data.DataStore;
import de.mysticgems.data.PlayerData;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class YellowGem {
	private YellowGem() {}

	public static void resize(ServerPlayerEntity target, boolean grow) {
		Config config = Config.get();
		PlayerData data = DataStore.get(target.getUuid());
		data.sizeFactor = MathHelper.clamp(grow ? config.growFactor : config.shrinkFactor, 0.1f, 5f);
		data.sizeUntil = System.currentTimeMillis() + config.sizeDurationSeconds * 1000L;
		DataStore.markDirty();
		Effects.burst(target, Gem.YELLOW, grow ? ModContent.GROW : ModContent.SHRINK);
	}

	/** Animiert die Größe schrittweise und wächst nur, wenn genug Platz ist. */
	public static void tick(ServerPlayerEntity player) {
		PlayerData data = DataStore.get(player.getUuid());
		if (data.sizeCurrent == 1f && data.sizeUntil == 0) return;
		float goal = System.currentTimeMillis() < data.sizeUntil ? data.sizeFactor : 1f;
		float current = data.sizeCurrent;
		if (current != goal) {
			float next = current < goal ? Math.min(goal, current + 0.06f) : Math.max(goal, current - 0.06f);
			if (next > current) {
				EntityDimensions size = player.getDimensions(player.getPose()).scaled(next / current);
				if (!player.getEntityWorld().isSpaceEmpty(player,
						size.getBoxAt(player.getX(), player.getY(), player.getZ()).contract(0.001))) return;
			}
			data.sizeCurrent = next;
			DataStore.markDirty();
			apply(player, next);
			if (player.age % 3 == 0) Effects.particles(player, Gem.YELLOW, 4);
		} else if (goal == 1f) {
			data.sizeUntil = 0;
			DataStore.markDirty();
		}
	}

	private static void apply(ServerPlayerEntity player, float factor) {
		EntityAttributeInstance scale = player.getAttributeInstance(EntityAttributes.SCALE);
		if (scale == null) return;
		scale.removeModifier(MysticGems.id("gem_size"));
		if (factor != 1f) {
			scale.addTemporaryModifier(new EntityAttributeModifier(MysticGems.id("gem_size"), factor - 1,
					EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
		player.calculateDimensions();
	}

	public static void onJoin(ServerPlayerEntity player) {
		apply(player, DataStore.get(player.getUuid()).sizeCurrent);
	}

	public static void reset(ServerPlayerEntity player) {
		PlayerData data = DataStore.get(player.getUuid());
		data.sizeFactor = data.sizeCurrent = 1f;
		data.sizeUntil = 0;
		apply(player, 1f);
		DataStore.markDirty();
	}
}
