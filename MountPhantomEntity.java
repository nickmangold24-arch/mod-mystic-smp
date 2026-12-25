package de.mysticgems.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Reitbares Phantom. Eigener Typ: brennt nicht in der Sonne, wird nie gespeichert.
 * Die Bewegung berechnet der Client des Reiters, dadurch ruckelt nichts.
 */
public class MountPhantomEntity extends PhantomEntity {
	/** Wird vom Client gesetzt, solange die Sprint-Taste gedrückt ist (Sinkflug). */
	public static boolean descendInput = false;

	public MountPhantomEntity(EntityType<? extends PhantomEntity> type, World world) {
		super(type, world);
		setNoGravity(true);
		setInvulnerable(true);
	}

	@Override
	protected void initGoals() {
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof PlayerEntity player ? player : null;
	}

	@Override
	protected void tickControlled(PlayerEntity rider, Vec3d input) {
		super.tickControlled(rider, input);
		setRotation(rider.getYaw(), rider.getPitch() * 0.5f);
		lastYaw = bodyYaw = headYaw = getYaw();
	}

	@Override
	protected Vec3d getControlledMovementInput(PlayerEntity rider, Vec3d input) {
		Vec3d forward = getRotationVector(rider.getPitch(), rider.getYaw());
		Vec3d left = getRotationVector(0f, rider.getYaw() - 90f);
		double speed = 0.75;
		Vec3d move = forward.multiply(input.z > 0 ? input.z : input.z * 0.5).add(left.multiply(input.x * 0.6));
		if (rider.isJumping()) move = move.add(0, 0.6, 0);
		if (getEntityWorld().isClient() && descendInput) move = move.add(0, -0.6, 0);
		return move.multiply(speed);
	}

	@Override
	protected float getSaddledSpeed(PlayerEntity rider) {
		return 0.75f;
	}

	@Override
	public void travel(Vec3d movement) {
		if (getControllingPassenger() == null) {
			setVelocity(Vec3d.ZERO);
			return;
		}
		// Weiches Beschleunigen und Abbremsen.
		setVelocity(getVelocity().multiply(0.75).add(movement.multiply(0.25)));
		move(MovementType.SELF, getVelocity());
	}
}
