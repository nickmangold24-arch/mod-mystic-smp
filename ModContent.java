package de.mysticgems;

import de.mysticgems.entity.MountPhantomEntity;
import de.mysticgems.gem.Gem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModContent {
	public static final Map<Gem, Item> GEMS = new EnumMap<>(Gem.class);
	public static EntityType<MountPhantomEntity> MOUNT_PHANTOM;
	public static SoundEvent UNLOCK, MORPH, PHANTOM, SHRINK, GROW, MIX;

	private ModContent() {}

	public static void register() {
		for (Gem gem : Gem.values()) {
			RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, MysticGems.id(gem.id + "_gem"));
			Item item = new Item(new Item.Settings().registryKey(key).maxCount(1).fireproof()
					.component(DataComponentTypes.ITEM_NAME,
							Text.translatable("item.mysticgems." + gem.id + "_gem").formatted(gem.formatting, Formatting.BOLD))
					.component(DataComponentTypes.LORE, new LoreComponent(List.of(
							Text.translatable("mysticgems.lore." + gem.id).formatted(Formatting.GRAY),
							Text.translatable("mysticgems.lore.keys").formatted(Formatting.DARK_GRAY)))));
			GEMS.put(gem, Registry.register(Registries.ITEM, key, item));
		}
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> GEMS.values().forEach(entries::add));

		RegistryKey<EntityType<?>> phantomKey = RegistryKey.of(RegistryKeys.ENTITY_TYPE, MysticGems.id("mount_phantom"));
		MOUNT_PHANTOM = Registry.register(Registries.ENTITY_TYPE, phantomKey,
				EntityType.Builder.<MountPhantomEntity>create(MountPhantomEntity::new, SpawnGroup.MISC)
						.dimensions(0.9f, 0.5f).passengerAttachments(0.3375f).maxTrackingRange(10).trackingTickInterval(1)
						.makeFireImmune().disableSaving().disableSummon().build(phantomKey));
		FabricDefaultAttributeRegistry.register(MOUNT_PHANTOM, MobEntity.createMobAttributes());

		UNLOCK = sound("unlock");
		MORPH = sound("morph");
		PHANTOM = sound("phantom");
		SHRINK = sound("shrink");
		GROW = sound("grow");
		MIX = sound("mix");
	}

	private static SoundEvent sound(String name) {
		return Registry.register(Registries.SOUND_EVENT, MysticGems.id(name), SoundEvent.of(MysticGems.id(name)));
	}
}
