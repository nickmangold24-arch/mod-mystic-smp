package de.mysticgems.client;

import de.mysticgems.gem.Ability;
import de.mysticgems.gem.Morphs;
import de.mysticgems.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Tierauswahl: freigeschaltete Tiere zuerst, gesperrte sind abgedunkelt. */
public class MorphScreen extends Screen {
	private static final int COLUMNS = 9, ROWS = 5, CELL = 24;
	private final Set<String> unlocked;
	private final List<EntityType<?>> types = new ArrayList<>(Morphs.all());
	private final List<Icon> icons = new ArrayList<>();
	private int page;

	private record Icon(int x, int y, ItemStack stack, boolean locked) {}

	public MorphScreen(String unlockedList) {
		super(Text.translatable("mysticgems.screen.morph"));
		unlocked = Arrays.stream(unlockedList.split(";")).collect(Collectors.toSet());
		types.sort(Comparator.comparing(t -> !unlocked.contains(id(t))));
	}

	private static String id(EntityType<?> type) {
		return Registries.ENTITY_TYPE.getId(type).toString();
	}

	@Override
	protected void init() {
		icons.clear();
		int left = width / 2 - COLUMNS * CELL / 2;
		int top = height / 2 - ROWS * CELL / 2;
		int perPage = COLUMNS * ROWS;
		int pages = Math.max(1, (types.size() + perPage - 1) / perPage);
		page = Math.floorMod(page, pages);
		for (int i = 0; i < perPage && page * perPage + i < types.size(); i++) {
			EntityType<?> type = types.get(page * perPage + i);
			boolean locked = !unlocked.contains(id(type));
			int x = left + (i % COLUMNS) * CELL;
			int y = top + (i / COLUMNS) * CELL;
			Text name = locked ? Text.translatable("mysticgems.screen.locked", type.getName()) : type.getName();
			ButtonWidget button = ButtonWidget.builder(Text.empty(), b -> {
				ClientPlayNetworking.send(new Payloads.Use(Ability.MORPH.key(), id(type)));
				close();
			}).dimensions(x, y, CELL - 2, CELL - 2).tooltip(Tooltip.of(name)).build();
			button.active = !locked;
			addDrawableChild(button);
			icons.add(new Icon(x + 3, y + 3, new ItemStack(SpawnEggItem.forEntity(type)), locked));
		}
		int bottom = top + ROWS * CELL + 4;
		addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { page--; clearAndInit(); })
				.dimensions(left, bottom, 30, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { page++; clearAndInit(); })
				.dimensions(left + COLUMNS * CELL - 32, bottom, 30, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - ROWS * CELL / 2 - 16, 0xFFFF5555);
		for (Icon icon : icons) {
			context.drawItem(icon.stack, icon.x, icon.y);
			if (icon.locked) context.fill(icon.x, icon.y, icon.x + 16, icon.y + 16, 0xC0000000);
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
