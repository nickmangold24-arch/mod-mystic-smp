package de.mysticgems.client;

import de.mysticgems.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class TargetScreen extends Screen {
	private static final int PER_PAGE = 8;
	private final String ability;
	private final String[] players;
	private int page;

	public TargetScreen(String ability, String players) {
		super(Text.translatable("mysticgems.screen.target"));
		this.ability = ability;
		this.players = players.split(";");
	}

	@Override
	protected void init() {
		int pages = Math.max(1, (players.length + PER_PAGE - 1) / PER_PAGE);
		page = Math.floorMod(page, pages);
		int top = height / 2 - PER_PAGE * 11;
		for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < players.length; i++) {
			String[] entry = players[page * PER_PAGE + i].split(",", 2);
			addDrawableChild(ButtonWidget.builder(Text.literal(entry[1]), b -> {
				ClientPlayNetworking.send(new Payloads.Use(ability, entry[0]));
				close();
			}).dimensions(width / 2 - 100, top + i * 22, 200, 20).build());
		}
		if (pages > 1) {
			addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { page++; clearAndInit(); })
					.dimensions(width / 2 - 20, top + PER_PAGE * 22 + 4, 40, 20).build());
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - PER_PAGE * 11 - 16, 0xFFFFFFFF);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
