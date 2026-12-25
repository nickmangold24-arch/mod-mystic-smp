package de.mysticgems.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.mysticgems.MysticGems;
import de.mysticgems.gem.Ability;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mysticgems.json");
	private static Config instance = new Config();

	public Map<String, Integer> cooldowns = new LinkedHashMap<>();
	public boolean actionbarCountdown = true;
	public int sizeDurationSeconds = 30;
	public float shrinkFactor = 0.4f;
	public float growFactor = 2.0f;
	/** Reichweite in Blöcken für Größenänderung an anderen Spielern. */
	public int sizeRange = 64;
	/** Reichweite für den Inventar-Mix, 0 = unbegrenzt. */
	public int mixRange = 0;

	public static Config get() {
		return instance;
	}

	public int cooldown(Ability ability) {
		return Math.max(0, cooldowns.getOrDefault(ability.key(), ability.defaultCooldown));
	}

	/** @return false, wenn die Datei fehlerhaft ist (die alten Werte bleiben dann aktiv). */
	public static boolean load() {
		try {
			Config loaded = new Config();
			if (Files.exists(FILE)) {
				loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Config.class);
				if (loaded == null) loaded = new Config();
				if (loaded.cooldowns == null) loaded.cooldowns = new LinkedHashMap<>();
			}
			for (Ability a : Ability.values()) loaded.cooldowns.putIfAbsent(a.key(), a.defaultCooldown);
			instance = loaded;
			save();
			return true;
		} catch (IOException | RuntimeException e) {
			MysticGems.LOGGER.error("Konfiguration konnte nicht geladen werden", e);
			return false;
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(instance), StandardCharsets.UTF_8);
		} catch (IOException e) {
			MysticGems.LOGGER.error("Konfiguration konnte nicht gespeichert werden", e);
		}
	}
}
