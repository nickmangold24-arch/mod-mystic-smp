package de.mysticgems.gem;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Aktive Verwandlungen und Tiereigenschaften. Wird von Server und Client benutzt. */
public final class Morphs {
	public static final Map<UUID, EntityType<?>> SERVER = new ConcurrentHashMap<>();
	public static final Map<UUID, EntityType<?>> CLIENT = new ConcurrentHashMap<>();

	public static final Set<String> FLYING = Set.of("phantom", "bee", "bat", "parrot", "allay", "vex", "ghast",
			"happy_ghast", "blaze", "wither");
	public static final Set<String> AQUATIC = Set.of("cod", "salmon", "tropical_fish", "pufferfish", "squid",
			"glow_squid", "dolphin", "guardian", "elder_guardian", "axolotl", "turtle", "frog", "tadpole", "drowned",
			"nautilus", "zombie_nautilus");
	public static final Set<String> CLIMBING = Set.of("spider", "cave_spider");
	public static final Set<String> FIRE_IMMUNE = Set.of("blaze", "ghast", "magma_cube", "strider",
			"zombified_piglin", "wither_skeleton", "wither", "zoglin");
	public static final Set<String> NIGHT_VISION = Set.of("bat", "cat", "ocelot", "spider", "cave_spider",
			"enderman", "phantom", "warden");
	public static final Set<String> NO_FALL = Set.of("chicken", "cat", "ocelot", "iron_golem", "slime", "magma_cube");

	public static final Map<Ability, Set<String>> ACTIVE = Map.of(
			Ability.TELEPORT, Set.of("enderman", "shulker"),
			Ability.FIREBALL, Set.of("blaze", "ghast"),
			Ability.LEAP, Set.of("frog", "rabbit", "goat", "horse", "spider", "cave_spider", "slime", "magma_cube"),
			Ability.SPIT, Set.of("llama", "trader_llama", "snow_golem"),
			Ability.EXPLODE, Set.of("creeper"));

	private Morphs() {}

	public static EntityType<?> of(Entity entity) {
		if (entity.getUuid() == null || entity.getEntityWorld() == null) return null;
		return (entity.getEntityWorld().isClient() ? CLIENT : SERVER).get(entity.getUuid());
	}

	public static String path(EntityType<?> type) {
		return type == null ? "" : Registries.ENTITY_TYPE.getId(type).getPath();
	}

	public static boolean is(Entity entity, Set<String> trait) {
		return trait.contains(path(of(entity)));
	}

	public static boolean isMorphable(EntityType<?> type) {
		// Der Enderdrache besteht aus mehreren Teilen und kann nicht als Spielerform dargestellt werden.
		return type != EntityType.ENDER_DRAGON && SpawnEggItem.forEntity(type) != null;
	}

	public static List<EntityType<?>> all() {
		return Registries.ENTITY_TYPE.stream().filter(Morphs::isMorphable)
				.sorted((a, b) -> Registries.ENTITY_TYPE.getId(a).toString().compareTo(Registries.ENTITY_TYPE.getId(b).toString()))
				.toList();
	}

	public static EntityType<?> parse(String id) {
		Identifier identifier = Identifier.tryParse(id);
		if (identifier == null || !Registries.ENTITY_TYPE.containsId(identifier)) return null;
		return Registries.ENTITY_TYPE.get(identifier);
	}
}
