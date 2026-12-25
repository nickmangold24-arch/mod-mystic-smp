package de.mysticgems.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class PlayerData {
	/** Gems, deren Fähigkeiten der Spieler benutzen darf. */
	public Set<String> owned = new HashSet<>();
	/** Gems, deren automatische Freischaltung bereits ausgelöst wurde. */
	public Set<String> claimed = new HashSet<>();
	/** Gems, die wegen eines vollen Inventars noch ausgegeben werden müssen. */
	public Set<String> pending = new HashSet<>();
	/** Freigeschaltete Verwandlungen (Entity-IDs). */
	public Set<String> morphs = new TreeSet<>();
	/** Fähigkeit -> Zeitpunkt (ms), an dem der Cooldown endet. */
	public Map<String, Long> cooldowns = new HashMap<>();
	public float sizeFactor = 1f;
	public float sizeCurrent = 1f;
	public long sizeUntil = 0;
	public boolean flightGranted = false;
}
