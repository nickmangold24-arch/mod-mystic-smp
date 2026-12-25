package de.mysticgems.gem;

import de.mysticgems.ModContent;
import de.mysticgems.data.Cooldowns;
import de.mysticgems.data.DataStore;
import de.mysticgems.data.PlayerData;
import de.mysticgems.net.Net;
import de.mysticgems.net.Payloads;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;

public final class RedGem {
	private RedGem() {}

	public static void clear() {
		Morphs.SERVER.clear();
	}

	public static void onKill(ServerPlayerEntity killer, LivingEntity victim) {
		EntityType<?> type = victim.getType();
		if (!Morphs.isMorphable(type)) return;
		if (DataStore.get(killer.getUuid()).morphs.add(Registries.ENTITY_TYPE.getId(type).toString())) {
			DataStore.markDirty();
			killer.sendMessage(Text.translatable("mysticgems.morph.learned", type.getName()), false);
		}
	}

	public static void openMenu(ServerPlayerEntity player) {
		Net.send(player, new Payloads.MorphMenu(String.join(";", new ArrayList<>(DataStore.get(player.getUuid()).morphs))));
	}

	public static void morph(ServerPlayerEntity player, String typeId) {
		EntityType<?> type = Morphs.parse(typeId);
		if (type == null || !Morphs.isMorphable(type) || !DataStore.get(player.getUuid()).morphs.contains(typeId)) return;
		if (player.hasVehicle() || player.isSpectator() || !Cooldowns.ready(player, Ability.MORPH)) return;

		// Passt die neue Hitbox an diese Stelle? Sonst würde der Spieler im Block stecken.
		EntityDimensions size = type.getDimensions().scaled(player.getScale());
		if (!player.getEntityWorld().isSpaceEmpty(player, size.getBoxAt(player.getX(), player.getY(), player.getZ()).contract(0.001))) {
			player.sendMessage(Text.translatable("mysticgems.no_space"), true);
			return;
		}
		revert(player);
		Morphs.SERVER.put(player.getUuid(), type);
		player.calculateDimensions();
		applyHealth(player, type);
		tick(player);
		Net.broadcastMorph(player, typeId);
		Cooldowns.start(player, Ability.MORPH);
		Effects.burst(player, Gem.RED, ModContent.MORPH);
	}

	/** @return true, wenn der Spieler vorher verwandelt war. */
	public static boolean revert(ServerPlayerEntity player) {
		boolean was = Morphs.SERVER.remove(player.getUuid()) != null;
		PlayerData data = DataStore.get(player.getUuid());
		if (data.flightGranted) {
			if (!player.isCreative() && !player.isSpectator()) {
				player.getAbilities().allowFlying = false;
				player.getAbilities().flying = false;
				player.sendAbilitiesUpdate();
			}
			data.flightGranted = false;
			DataStore.markDirty();
		}
		EntityAttributeInstance health = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
		if (health != null) health.removeModifier(de.mysticgems.MysticGems.id("morph_health"));
		if (was) {
			player.calculateDimensions();
			Net.broadcastMorph(player, "");
			Effects.burst(player, Gem.RED, ModContent.MORPH);
		}
		return was;
	}

	/** Nach Join/Respawn: alte Flugrechte entfernen und alle Verwandlungen an den Client senden. */
	public static void onJoin(ServerPlayerEntity player) {
		revert(player);
		Morphs.SERVER.forEach((uuid, type) ->
				Net.send(player, new Payloads.MorphSync(uuid.toString(), Registries.ENTITY_TYPE.getId(type).toString())));
	}

	@SuppressWarnings("unchecked")
	private static void applyHealth(ServerPlayerEntity player, EntityType<?> type) {
		if (!DefaultAttributeRegistry.hasDefinitionFor((EntityType<? extends LivingEntity>) type)) return;
		double mobHealth = DefaultAttributeRegistry.get((EntityType<? extends LivingEntity>) type)
				.getBaseValue(EntityAttributes.MAX_HEALTH);
		double bonus = MathHelper.clamp(mobHealth, 6, 40) - 20;
		EntityAttributeInstance health = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
		if (health == null || bonus == 0) return;
		health.addTemporaryModifier(new EntityAttributeModifier(de.mysticgems.MysticGems.id("morph_health"), bonus,
				EntityAttributeModifier.Operation.ADD_VALUE));
		if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
	}

	public static void tick(ServerPlayerEntity player) {
		String mob = Morphs.path(Morphs.of(player));
		if (mob.isEmpty()) return;
		if (Morphs.FLYING.contains(mob) && !player.getAbilities().allowFlying) {
			player.getAbilities().allowFlying = true;
			player.sendAbilitiesUpdate();
			DataStore.get(player.getUuid()).flightGranted = true;
			DataStore.markDirty();
		}
		if (Morphs.AQUATIC.contains(mob)) effect(player, StatusEffects.WATER_BREATHING, 60, 0);
		if (mob.equals("dolphin")) effect(player, StatusEffects.DOLPHINS_GRACE, 60, 0);
		if (mob.equals("axolotl") && player.isTouchingWater()) effect(player, StatusEffects.REGENERATION, 60, 0);
		if (mob.equals("chicken")) effect(player, StatusEffects.SLOW_FALLING, 30, 0);
		if (Morphs.FIRE_IMMUNE.contains(mob)) effect(player, StatusEffects.FIRE_RESISTANCE, 60, 0);
		if (Morphs.NIGHT_VISION.contains(mob)) effect(player, StatusEffects.NIGHT_VISION, 260, 0);
		switch (mob) {
			case "horse" -> effect(player, StatusEffects.SPEED, 30, 1);
			case "ocelot" -> effect(player, StatusEffects.SPEED, 30, 2);
			case "cat", "wolf", "fox" -> effect(player, StatusEffects.SPEED, 30, 0);
			case "iron_golem", "ravager" -> effect(player, StatusEffects.STRENGTH, 30, 0);
			case "warden" -> effect(player, StatusEffects.STRENGTH, 30, 1);
			case "rabbit", "goat" -> effect(player, StatusEffects.JUMP_BOOST, 30, 1);
			case "frog" -> effect(player, StatusEffects.JUMP_BOOST, 30, 0);
			default -> {}
		}
	}

	private static void effect(ServerPlayerEntity player, RegistryEntry<StatusEffect> effect, int ticks, int level) {
		player.addStatusEffect(new StatusEffectInstance(effect, ticks, level, true, false, false));
	}

	public static boolean preventsFallDamage(ServerPlayerEntity player) {
		return Morphs.is(player, Morphs.NO_FALL) || Morphs.is(player, Morphs.FLYING);
	}

	public static void activate(ServerPlayerEntity player, Ability ability) {
		if (!Morphs.is(player, Morphs.ACTIVE.get(ability))) {
			player.sendMessage(Text.translatable("mysticgems.morph.not_possible"), true);
			return;
		}
		if (!Cooldowns.ready(player, ability)) return;
		ServerWorld world = (ServerWorld) player.getEntityWorld();
		Vec3d look = player.getRotationVector();
		Vec3d eye = player.getEyePos();
		switch (ability) {
			case TELEPORT -> {
				HitResult hit = player.raycast(32, 1f, false);
				// Vom Ziel aus zurückgehen, bis die Hitbox frei steht.
				Vec3d target = null;
				for (double back = 0.5; back < eye.distanceTo(hit.getPos()) && target == null; back += 0.5) {
					Vec3d pos = hit.getPos().subtract(look.multiply(back));
					if (world.isSpaceEmpty(player, player.getDimensions(EntityPose.STANDING).getBoxAt(pos))) target = pos;
				}
				if (target == null) {
					player.sendMessage(Text.translatable("mysticgems.no_space"), true);
					return;
				}
				Effects.burst(player, Gem.RED, ModContent.MORPH);
				player.requestTeleport(target.x, target.y, target.z);
				player.onLanding();
			}
			case FIREBALL -> {
				boolean ghast = Morphs.path(Morphs.of(player)).equals("ghast");
				var ball = ghast ? new FireballEntity(world, player, look, 1) : new SmallFireballEntity(world, player, look);
				ball.setPosition(eye.add(look.multiply(ghast ? 3.0 : 1.2)));
				world.spawnEntity(ball);
			}
			case SPIT -> {
				SnowballEntity ball = new SnowballEntity(world, player, new ItemStack(Items.SNOWBALL));
				ball.setVelocity(player, player.getPitch(), player.getYaw(), 0f, 2f, 0.5f);
				world.spawnEntity(ball);
			}
			case LEAP -> {
				player.setVelocity(look.x * 1.3, Math.max(0.5, look.y + 0.4), look.z * 1.3);
				player.knockedBack = true;
				Effects.particles(player, Gem.RED, 20);
			}
			case EXPLODE -> world.createExplosion(player, player.getX(), player.getY() + 0.5, player.getZ(), 3f,
					World.ExplosionSourceType.NONE);
			default -> {
				return;
			}
		}
		Cooldowns.start(player, ability);
	}
}
