package de.mysticgems.gem;

import de.mysticgems.ModContent;
import de.mysticgems.data.DataStore;
import de.mysticgems.data.PlayerData;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Set;

public final class GemManager {
	private static final Identifier IT_SPREADS = Identifier.of("minecraft", "adventure/kill_mob_near_sculk_catalyst");
	/** Dieses Advancement vergibt Minecraft genau beim Sieg über einen Raid. */
	private static final Identifier RAID_WON = Identifier.of("minecraft", "adventure/hero_of_the_village");

	private GemManager() {}

	public static boolean has(ServerPlayerEntity player, Gem gem) {
		return DataStore.get(player.getUuid()).owned.contains(gem.id);
	}

	/** Automatische Freischaltung: pro Spieler und Gem nur ein einziges Mal. */
	public static void unlock(ServerPlayerEntity player, Gem gem) {
		PlayerData data = DataStore.get(player.getUuid());
		if (!data.claimed.add(gem.id)) return;
		give(player, gem);
		player.sendMessage(Text.translatable("mysticgems.unlocked",
				Text.translatable("item.mysticgems." + gem.id + "_gem").formatted(gem.formatting)), false);
		Effects.burst(player, gem, ModContent.UNLOCK);
	}

	public static void give(ServerPlayerEntity player, Gem gem) {
		PlayerData data = DataStore.get(player.getUuid());
		data.claimed.add(gem.id);
		data.owned.add(gem.id);
		data.pending.add(gem.id);
		deliver(player);
		if (data.pending.contains(gem.id)) {
			player.sendMessage(Text.translatable("mysticgems.pending"), false);
		}
		DataStore.markDirty();
		DataStore.saveIfDirty();
	}

	private static void deliver(ServerPlayerEntity player) {
		PlayerData data = DataStore.get(player.getUuid());
		for (Gem gem : Gem.values()) {
			if (!data.pending.contains(gem.id) || player.getInventory().getEmptySlot() == -1) continue;
			if (player.getInventory().insertStack(new ItemStack(ModContent.GEMS.get(gem)))) {
				data.pending.remove(gem.id);
				DataStore.markDirty();
			}
		}
	}

	public static void remove(ServerPlayerEntity player, Gem gem) {
		PlayerData data = DataStore.get(player.getUuid());
		data.owned.remove(gem.id);
		data.pending.remove(gem.id);
		data.claimed.add(gem.id);
		for (int i = 0; i < player.getInventory().size(); i++) {
			if (player.getInventory().getStack(i).isOf(ModContent.GEMS.get(gem))) {
				player.getInventory().setStack(i, ItemStack.EMPTY);
			}
		}
		if (player.currentScreenHandler.getCursorStack().isOf(ModContent.GEMS.get(gem))) {
			player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
		}
		if (gem == Gem.RED) RedGem.revert(player);
		if (gem == Gem.BLUE) BlueGem.remove(player.getUuid());
		DataStore.markDirty();
		DataStore.saveIfDirty();
	}

	public static void tick(ServerPlayerEntity player) {
		if (!player.isSpectator()) deliver(player);
		if (player.getInventory().containsAny(Set.of(Items.DRAGON_EGG))) unlock(player, Gem.PURPLE);
		for (Gem gem : Gem.values()) {
			if (player.getMainHandStack().isOf(ModContent.GEMS.get(gem))
					|| player.getOffHandStack().isOf(ModContent.GEMS.get(gem))) {
				Effects.particles(player, gem, 3);
			}
		}
	}

	public static void onAdvancement(ServerPlayerEntity player, Identifier id) {
		if (IT_SPREADS.equals(id)) unlock(player, Gem.BLUE);
		if (RAID_WON.equals(id)) unlock(player, Gem.YELLOW);
	}

	/** Für Spieler, die die Bedingung schon vor der Installation erfüllt hatten. */
	public static void checkAdvancements(ServerPlayerEntity player) {
		MinecraftServer server = ((ServerWorld) player.getEntityWorld()).getServer();
		for (Identifier id : new Identifier[]{IT_SPREADS, RAID_WON}) {
			AdvancementEntry entry = server.getAdvancementLoader().get(id);
			if (entry != null && player.getAdvancementTracker().getProgress(entry).isDone()) onAdvancement(player, id);
		}
	}
}
