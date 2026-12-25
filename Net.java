package de.mysticgems.net;

import de.mysticgems.data.Config;
import de.mysticgems.data.Cooldowns;
import de.mysticgems.gem.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.List;
import java.util.UUID;

public final class Net {
	private Net() {}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(Payloads.Use.ID, Payloads.Use.CODEC);
		PayloadTypeRegistry.playS2C().register(Payloads.MorphMenu.ID, Payloads.MorphMenu.CODEC);
		PayloadTypeRegistry.playS2C().register(Payloads.TargetMenu.ID, Payloads.TargetMenu.CODEC);
		PayloadTypeRegistry.playS2C().register(Payloads.MorphSync.ID, Payloads.MorphSync.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Payloads.Use.ID,
				(payload, context) -> handle(context.player(), payload));
	}

	public static void send(ServerPlayerEntity player, CustomPayload payload) {
		if (ServerPlayNetworking.canSend(player, payload.getId())) ServerPlayNetworking.send(player, payload);
	}

	public static void broadcastMorph(ServerPlayerEntity player, String type) {
		MinecraftServer server = ((ServerWorld) player.getEntityWorld()).getServer();
		Payloads.MorphSync packet = new Payloads.MorphSync(player.getUuid().toString(), type);
		server.getPlayerManager().getPlayerList().forEach(other -> send(other, packet));
	}

	/** Einziger Einstiegspunkt für Fähigkeiten: hier wird alles serverseitig geprüft. */
	private static void handle(ServerPlayerEntity player, Payloads.Use packet) {
		Ability ability = Ability.byKey(packet.ability());
		if (ability == null || !player.isAlive() || player.isSpectator()) return;
		// Zurückverwandeln und Absteigen funktionieren immer (nach Cooldown), damit niemand festhängt.
		if (ability != Ability.REVERT && ability != Ability.DISMOUNT && !GemManager.has(player, ability.gem)) {
			player.sendMessage(Text.translatable("mysticgems.no_gem"), true);
			return;
		}
		switch (ability) {
			case MORPH -> {
				if (!Cooldowns.ready(player, ability)) return;
				if (packet.argument().isEmpty()) RedGem.openMenu(player);
				else RedGem.morph(player, packet.argument());
			}
			case REVERT -> {
				if (Cooldowns.ready(player, ability) && RedGem.revert(player)) Cooldowns.start(player, ability);
			}
			case TELEPORT, FIREBALL, LEAP, SPIT, EXPLODE -> RedGem.activate(player, ability);
			case SUMMON -> BlueGem.summon(player);
			case DISMOUNT -> BlueGem.dismount(player);
			case SHRINK_SELF, GROW_SELF -> {
				if (!Cooldowns.ready(player, ability)) return;
				YellowGem.resize(player, ability == Ability.GROW_SELF);
				Cooldowns.start(player, ability);
			}
			case SHRINK_OTHER, GROW_OTHER, MIX -> targeted(player, ability, packet.argument());
		}
	}

	private static void targeted(ServerPlayerEntity player, Ability ability, String argument) {
		if (!Cooldowns.ready(player, ability)) return;
		int range = ability == Ability.MIX ? Config.get().mixRange : Config.get().sizeRange;
		MinecraftServer server = ((ServerWorld) player.getEntityWorld()).getServer();
		List<ServerPlayerEntity> targets = server.getPlayerManager().getPlayerList().stream()
				.filter(t -> t != player && t.isAlive() && !t.isSpectator())
				.filter(t -> range <= 0 || (t.getEntityWorld() == player.getEntityWorld() && t.squaredDistanceTo(player) <= (double) range * range))
				.toList();
		if (argument.isEmpty()) {
			if (targets.isEmpty()) {
				player.sendMessage(Text.translatable("mysticgems.no_target"), true);
				return;
			}
			String list = String.join(";", targets.stream().map(t -> t.getUuid() + "," + t.getName().getString()).toList());
			send(player, new Payloads.TargetMenu(ability.key(), list));
			return;
		}
		ServerPlayerEntity target = targets.stream().filter(t -> t.getUuid().toString().equals(argument)).findFirst().orElse(null);
		if (target == null) {
			player.sendMessage(Text.translatable("mysticgems.no_target"), true);
			return;
		}
		if (ability == Ability.MIX) PurpleGem.mix(player, target);
		else YellowGem.resize(target, ability == Ability.GROW_OTHER);
		Cooldowns.start(player, ability);
	}
}
