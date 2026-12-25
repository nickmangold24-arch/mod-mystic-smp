package de.mysticgems.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.mysticgems.data.Config;
import de.mysticgems.data.DataStore;
import de.mysticgems.gem.Ability;
import de.mysticgems.gem.Gem;
import de.mysticgems.gem.GemManager;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class MysticCommand {
	private MysticCommand() {}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		var cooldown = literal("cooldown");
		var reset = literal("reset");
		for (Gem gem : Gem.values()) {
			var set = literal(gem.id);
			var clear = literal(gem.id);
			for (Ability ability : Ability.values()) {
				if (ability.gem != gem) continue;
				set.then(literal(ability.name).then(argument("seconds", IntegerArgumentType.integer(0, 86400))
						.executes(c -> setCooldown(c, ability, IntegerArgumentType.getInteger(c, "seconds")))));
				clear.then(literal(ability.name).executes(c -> resetCooldown(c, ability)));
			}
			cooldown.then(set);
			reset.then(clear);
		}
		cooldown.then(reset);
		cooldown.then(literal("resetall").executes(c -> {
			for (Ability ability : Ability.values()) resetCooldown(c, ability);
			return 1;
		}));

		dispatcher.register(literal("mystic")
				.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
				.then(cooldown)
				.then(literal("cooldowns").executes(c -> {
					for (Ability a : Ability.values()) reply(c, a.gem.id + " " + a.name + ": " + Config.get().cooldown(a) + "s");
					return 1;
				}))
				.then(gemCommand("give"))
				.then(gemCommand("remove"))
				.then(literal("list").then(argument("player", EntityArgumentType.player()).executes(c -> {
					ServerPlayerEntity player = EntityArgumentType.getPlayer(c, "player");
					var data = DataStore.get(player.getUuid());
					reply(c, player.getName().getString() + ": "
							+ (data.owned.isEmpty() ? "-" : String.join(", ", data.owned))
							+ (data.pending.isEmpty() ? "" : " (noch nicht ausgegeben: " + String.join(", ", data.pending) + ")"));
					return 1;
				})))
				.then(literal("reload").executes(c -> {
					if (Config.load()) reply(c, "Mystic Gems: Konfiguration neu geladen.");
					else c.getSource().sendError(Text.literal("Konfiguration fehlerhaft, siehe Server-Log."));
					return 1;
				}))
				.then(literal("help").executes(MysticCommand::help))
				.executes(MysticCommand::help));
	}

	private static LiteralArgumentBuilder<ServerCommandSource> gemCommand(String name) {
		var player = argument("player", EntityArgumentType.player());
		for (Gem gem : Gem.values()) {
			player.then(literal(gem.id).executes(c -> change(c, gem, name.equals("give"))));
		}
		return literal(name).then(player);
	}

	private static int change(CommandContext<ServerCommandSource> c, Gem gem, boolean give) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(c, "player");
		if (give) GemManager.give(player, gem);
		else GemManager.remove(player, gem);
		reply(c, (give ? "Gem gegeben: " : "Gem entfernt: ") + gem.id + " -> " + player.getName().getString());
		return 1;
	}

	private static int setCooldown(CommandContext<ServerCommandSource> c, Ability ability, int seconds) {
		Config.get().cooldowns.put(ability.key(), seconds);
		Config.save();
		reply(c, "Cooldown " + ability.gem.id + " " + ability.name + " = " + seconds + "s");
		return 1;
	}

	/** Setzt den Wert auf den Standard und beendet laufende Cooldowns aller Spieler. */
	private static int resetCooldown(CommandContext<ServerCommandSource> c, Ability ability) {
		DataStore.clearCooldown(ability.key());
		return setCooldown(c, ability, ability.defaultCooldown);
	}

	private static int help(CommandContext<ServerCommandSource> c) {
		Arrays.asList(
				"/mystic give|remove <Spieler> <red|blue|yellow|purple>",
				"/mystic list <Spieler>",
				"/mystic cooldown <Gem> <Fähigkeit> <Sekunden>",
				"/mystic cooldown reset <Gem> <Fähigkeit>",
				"/mystic cooldown resetall",
				"/mystic cooldowns",
				"/mystic reload",
				"/mystic help").forEach(line -> reply(c, line));
		return 1;
	}

	private static void reply(CommandContext<ServerCommandSource> c, String text) {
		c.getSource().sendFeedback(() -> Text.literal(text), false);
	}
}
