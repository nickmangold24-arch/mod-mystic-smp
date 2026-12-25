package de.mysticgems.client;

import de.mysticgems.gem.Morphs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Hält für jeden verwandelten Spieler ein unsichtbar "mitlaufendes" Tier, das an seiner Stelle gezeichnet wird. */
public final class MorphRender {
	private static final Map<UUID, LivingEntity> FAKES = new HashMap<>();
	private static final Map<UUID, PlayerEntity> OWNERS = new HashMap<>();

	private MorphRender() {}

	public static void clear() {
		FAKES.clear();
		OWNERS.clear();
	}

	public static void refresh(MinecraftClient client, UUID uuid) {
		FAKES.remove(uuid);
		OWNERS.remove(uuid);
		if (client.world == null) return;
		PlayerEntity player = client.world.getPlayerByUuid(uuid);
		if (player != null) player.calculateDimensions();
	}

	public static void tick(MinecraftClient client) {
		Morphs.CLIENT.forEach((uuid, type) -> {
			PlayerEntity player = client.world.getPlayerByUuid(uuid);
			if (player == null) return;
			LivingEntity fake = FAKES.get(uuid);
			if (fake == null || fake.getEntityWorld() != client.world || OWNERS.get(uuid) != player) {
				fake = create(client, type);
				if (fake == null) return;
				FAKES.put(uuid, fake);
				OWNERS.put(uuid, player);
				player.calculateDimensions();
			}
			fake.age++;
			fake.limbAnimator.updateLimbs(player.limbAnimator.getSpeed(), 1f, 1f);
		});
	}

	private static LivingEntity create(MinecraftClient client, EntityType<?> type) {
		Entity entity = type.create(client.world, SpawnReason.COMMAND);
		if (!(entity instanceof LivingEntity living)) return null;
		if (living instanceof MobEntity mob) mob.setAiDisabled(true);
		return living;
	}

	/** Überträgt Position und Blickrichtung direkt vor dem Zeichnen. */
	public static Entity replacement(Entity original) {
		if (!(original instanceof PlayerEntity player) || player.isSpectator() || player.isInvisible()) return null;
		LivingEntity fake = FAKES.get(player.getUuid());
		if (fake == null || OWNERS.get(player.getUuid()) != player) return null;
		fake.setPosition(player.getX(), player.getY(), player.getZ());
		fake.lastX = player.lastX;
		fake.lastY = player.lastY;
		fake.lastZ = player.lastZ;
		fake.lastRenderX = player.lastRenderX;
		fake.lastRenderY = player.lastRenderY;
		fake.lastRenderZ = player.lastRenderZ;
		fake.setYaw(player.getYaw());
		fake.setPitch(player.getPitch());
		fake.lastYaw = player.lastYaw;
		fake.lastPitch = player.lastPitch;
		fake.bodyYaw = player.bodyYaw;
		fake.lastBodyYaw = player.lastBodyYaw;
		fake.headYaw = player.headYaw;
		fake.lastHeadYaw = player.lastHeadYaw;
		fake.hurtTime = player.hurtTime;
		fake.deathTime = player.deathTime;
		fake.setOnGround(player.isOnGround());
		EntityAttributeInstance scale = fake.getAttributeInstance(EntityAttributes.SCALE);
		if (scale != null) scale.setBaseValue(player.getScale());
		if (player != MinecraftClient.getInstance().player) {
			fake.setCustomName(player.getName());
			fake.setCustomNameVisible(true);
		}
		return fake;
	}
}
