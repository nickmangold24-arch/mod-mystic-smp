package de.mysticgems;

import de.mysticgems.command.MysticCommand;
import de.mysticgems.data.Config;
import de.mysticgems.data.Cooldowns;
import de.mysticgems.data.DataStore;
import de.mysticgems.gem.*;
import de.mysticgems.net.Net;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MysticGems implements ModInitializer {
	public static final String MOD_ID = "mysticgems";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		Config.load();
		ModContent.register();
		Net.register();
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> MysticCommand.register(dispatcher));

		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			BlueGem.clear();
			RedGem.clear();
			DataStore.load(server);
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			server.getPlayerManager().getPlayerList().forEach(MysticGems::cleanup);
			DataStore.markDirty();
			DataStore.saveIfDirty();
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			RedGem.onJoin(player);
			YellowGem.onJoin(player);
			GemManager.checkAdvancements(player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			cleanup(handler.getPlayer());
			DataStore.saveIfDirty();
		});

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (source.getAttacker() instanceof ServerPlayerEntity killer && killer != entity) {
				RedGem.onKill(killer, entity);
			}
			if (entity instanceof ServerPlayerEntity player) {
				cleanup(player);
				YellowGem.reset(player);
			}
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof ServerPlayerEntity player && source.isOf(DamageTypes.FALL) && RedGem.preventsFallDamage(player)));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> RedGem.onJoin(newPlayer));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			int tick = server.getTicks();
			BlueGem.tick(server);
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				if (!player.isAlive()) continue;
				YellowGem.tick(player);
				if (tick % 10 == 0) {
					RedGem.tick(player);
					GemManager.tick(player);
				}
				if (tick % 20 == 0 && Config.get().actionbarCountdown) Cooldowns.showActionbar(player);
			}
			if (tick % 20 == 0) DataStore.saveIfDirty();
		});
	}

	/** Beendet alle vorübergehenden Effekte (Tod, Disconnect, Serverstopp). */
	private static void cleanup(ServerPlayerEntity player) {
		BlueGem.remove(player.getUuid());
		RedGem.revert(player);
	}
}
