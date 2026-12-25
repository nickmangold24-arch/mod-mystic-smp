package de.mysticgems.gem;

import de.mysticgems.ModContent;
import de.mysticgems.data.Cooldowns;
import de.mysticgems.entity.MountPhantomEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.SpawnReason;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BlueGem {
	private static final Map<UUID, MountPhantomEntity> PHANTOMS = new HashMap<>();

	private BlueGem() {}

	public static void clear() {
		PHANTOMS.clear();
	}

	/** Erneutes Drücken entfernt das Phantom wieder. */
	public static void summon(ServerPlayerEntity player) {
		if (PHANTOMS.containsKey(player.getUuid())) {
			dismount(player);
			return;
		}
		if (player.isSpectator() || player.hasVehicle() || !Cooldowns.ready(player, Ability.SUMMON)) return;
		ServerWorld world = (ServerWorld) player.getEntityWorld();
		MountPhantomEntity phantom = ModContent.MOUNT_PHANTOM.create(world, SpawnReason.TRIGGERED);
		if (phantom == null) return;
		phantom.refreshPositionAndAngles(player.getX(), player.getY() + 0.5, player.getZ(), player.getYaw(), 0f);
		if (!world.isSpaceEmpty(phantom)) {
			player.sendMessage(Text.translatable("mysticgems.no_space"), true);
			return;
		}
		RedGem.revert(player);
		world.spawnEntity(phantom);
		if (!player.startRiding(phantom, true, true)) {
			phantom.discard();
			return;
		}
		PHANTOMS.put(player.getUuid(), phantom);
		Cooldowns.start(player, Ability.SUMMON);
		Effects.burst(player, Gem.BLUE, ModContent.PHANTOM);
	}

	public static void dismount(ServerPlayerEntity player) {
		if (!PHANTOMS.containsKey(player.getUuid()) || !Cooldowns.ready(player, Ability.DISMOUNT)) return;
		remove(player.getUuid());
		player.onLanding();
		Cooldowns.start(player, Ability.DISMOUNT);
		Effects.burst(player, Gem.BLUE, ModContent.PHANTOM);
	}

	public static void remove(UUID owner) {
		MountPhantomEntity phantom = PHANTOMS.remove(owner);
		if (phantom != null) {
			phantom.removeAllPassengers();
			phantom.discard();
		}
	}

	public static void tick(MinecraftServer server) {
		PHANTOMS.entrySet().removeIf(entry -> {
			MountPhantomEntity phantom = entry.getValue();
			ServerPlayerEntity owner = server.getPlayerManager().getPlayer(entry.getKey());
			if (owner != null && owner.isAlive() && phantom.isAlive() && owner.getVehicle() == phantom) {
				if (server.getTicks() % 5 == 0) Effects.particles(phantom, Gem.BLUE, 2);
				return false;
			}
			phantom.discard();
			return true;
		});
	}
}
