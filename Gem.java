package de.mysticgems.gem;

import net.minecraft.util.Formatting;

public enum Gem {
	RED("red", 0x8B0000, Formatting.DARK_RED),
	BLUE("blue", 0x102A8B, Formatting.DARK_BLUE),
	YELLOW("yellow", 0xB8860B, Formatting.GOLD),
	PURPLE("purple", 0x4B0082, Formatting.DARK_PURPLE);

	public final String id;
	public final int color;
	public final Formatting formatting;

	Gem(String id, int color, Formatting formatting) {
		this.id = id;
		this.color = color;
		this.formatting = formatting;
	}

	public static Gem byId(String id) {
		for (Gem gem : values()) if (gem.id.equals(id)) return gem;
		return null;
	}
}
