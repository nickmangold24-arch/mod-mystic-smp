package de.mysticgems.data;

import de.mysticgems.gem.Ability;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Serverseitige Cooldowns. Echtzeit, daher weder durch Relog, Tod noch Neustart umgehbar. */
public final class Cooldowns {
	private Cooldowns() {}

	public static long remaining(ServerPlayerEntity player, Ability ability) {
		long end = DataStore.get(player.getUuid()).cooldowns.getOrDefault(ability.key(), 0L);
		long left = end - System.currentTimeMillis();
		return left <= 0 ? 0 : (left + 999) / 1000;
	}

	/** Meldet dem Spieler die Restzeit, falls die Fähigkeit noch nicht bereit ist. */
	public static boolean ready(ServerPlayerEntity player, Ability ability) {
		long seconds = remaining(player, ability);
		if (seconds == 0) return true;
		player.sendMessage(Text.translatable("mysticgems.cooldown.wait",
				Text.translatable("ability.mysticgems." + ability.name), seconds).formatted(Formatting.RED), true);
		return false;
	}

	public static void start(ServerPlayerEntity player, Ability ability) {
		int seconds = Config.get().cooldown(ability);
		if (seconds <= 0) return;
		DataStore.get(player.getUuid()).cooldowns.put(ability.key(), System.currentTimeMillis() + seconds * 1000L);
		DataStore.markDirty();
	}

	public static void showActionbar(ServerPlayerEntity player) {
		MutableText line = null;
		for (Ability ability : Ability.values()) {
			long seconds = remaining(player, ability);
			if (seconds == 0) continue;
			if (line == null) line = Text.empty();
			else line.append("  |  ");
			line.append(Text.translatable("ability.mysticgems." + ability.name).formatted(ability.gem.formatting))
					.append(" " + seconds + "s");
		}
		if (line != null) player.sendMessage(line, true);
	}
}
