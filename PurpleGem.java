package de.mysticgems.gem;

import de.mysticgems.ModContent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PurpleGem {
	/** 0-35 Hotbar und Inventar, 36-39 Rüstung, 40 Offhand. */
	private static final int SLOTS = 41;

	private PurpleGem() {}

	public static void mix(ServerPlayerEntity user, ServerPlayerEntity target) {
		// Offene Container schließen: Items am Mauszeiger und im Craftingfeld gehen zurück ins Inventar.
		target.closeHandledScreen();
		PlayerInventory inventory = target.getInventory();
		List<ItemStack> stacks = new ArrayList<>(SLOTS);
		for (int i = 0; i < SLOTS; i++) stacks.add(inventory.getStack(i));
		// Dieselben Stack-Objekte werden nur umsortiert: nichts wird kopiert oder gelöscht.
		Collections.shuffle(stacks);
		for (int i = 0; i < SLOTS; i++) inventory.setStack(i, stacks.get(i));
		inventory.markDirty();
		target.playerScreenHandler.sendContentUpdates();
		target.sendMessage(Text.translatable("mysticgems.mixed", user.getName()), false);
		Effects.burst(target, Gem.PURPLE, ModContent.MIX);
		Effects.particles(user, Gem.PURPLE, 15);
	}
}
