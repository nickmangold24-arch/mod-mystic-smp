package de.mysticgems.gem;

import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

/** Sichtbare und hörbare Effekte, die alle Spieler mitbekommen. */
public final class Effects {
	private Effects() {}

	public static void particles(Entity entity, Gem gem, int count) {
		ServerWorld world = (ServerWorld) entity.getEntityWorld();
		world.spawnParticles(new DustParticleEffect(gem.color, 1.3f), entity.getX(), entity.getY() + 1.0, entity.getZ(),
				count, 0.4, 0.7, 0.4, 0.02);
	}

	public static void sound(Entity entity, SoundEvent sound) {
		entity.getEntityWorld().playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundCategory.PLAYERS, 1f, 1f);
	}

	public static void burst(Entity entity, Gem gem, SoundEvent sound) {
		particles(entity, gem, 40);
		sound(entity, sound);
	}
}
