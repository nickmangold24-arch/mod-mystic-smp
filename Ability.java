package de.mysticgems.gem;

/** Jede Fähigkeit hat eine eigene Taste und einen eigenen Cooldown (Standardwert in Sekunden). */
public enum Ability {
	MORPH(Gem.RED, "morph", 10),
	REVERT(Gem.RED, "revert", 0),
	TELEPORT(Gem.RED, "teleport", 5),
	FIREBALL(Gem.RED, "fireball", 4),
	LEAP(Gem.RED, "leap", 3),
	SPIT(Gem.RED, "spit", 2),
	EXPLODE(Gem.RED, "explode", 30),
	SUMMON(Gem.BLUE, "summon", 30),
	DISMOUNT(Gem.BLUE, "dismount", 0),
	SHRINK_SELF(Gem.YELLOW, "shrinkself", 45),
	GROW_SELF(Gem.YELLOW, "growself", 45),
	SHRINK_OTHER(Gem.YELLOW, "shrinkother", 60),
	GROW_OTHER(Gem.YELLOW, "growother", 60),
	MIX(Gem.PURPLE, "mix", 120);

	public final Gem gem;
	public final String name;
	public final int defaultCooldown;

	Ability(Gem gem, String name, int defaultCooldown) {
		this.gem = gem;
		this.name = name;
		this.defaultCooldown = defaultCooldown;
	}

	public String key() {
		return gem.id + "." + name;
	}

	public static Ability byKey(String key) {
		for (Ability a : values()) if (a.key().equals(key)) return a;
		return null;
	}
}
