package de.mysticgems.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import de.mysticgems.MysticGems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Dauerhafte Spielerdaten in <Welt>/mysticgems.json. */
public final class DataStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Map<String, PlayerData> players = new HashMap<>();
	private static Path file;
	private static boolean dirty;

	private DataStore() {}

	public static void load(MinecraftServer server) {
		file = server.getSavePath(WorldSavePath.ROOT).resolve("mysticgems.json");
		players = new HashMap<>();
		dirty = false;
		if (!Files.exists(file)) return;
		try {
			Map<String, PlayerData> loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8),
					new TypeToken<HashMap<String, PlayerData>>() {}.getType());
			if (loaded != null) players = loaded;
		} catch (IOException | RuntimeException e) {
			// Lieber nicht starten, als die Freischaltungen aller Spieler zu überschreiben.
			throw new IllegalStateException("mysticgems.json ist beschädigt: " + file, e);
		}
	}

	public static PlayerData get(UUID uuid) {
		return players.computeIfAbsent(uuid.toString(), k -> new PlayerData());
	}

	public static void clearCooldown(String ability) {
		players.values().forEach(data -> data.cooldowns.remove(ability));
		markDirty();
	}

	public static void markDirty() {
		dirty = true;
	}

	public static void saveIfDirty() {
		if (!dirty || file == null) return;
		try {
			Path tmp = file.resolveSibling("mysticgems.json.tmp");
			Files.writeString(tmp, GSON.toJson(players), StandardCharsets.UTF_8);
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
			dirty = false;
		} catch (IOException e) {
			MysticGems.LOGGER.error("Spielerdaten konnten nicht gespeichert werden", e);
		}
	}
}
