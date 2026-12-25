package de.mysticgems.client;

import de.mysticgems.ModContent;
import de.mysticgems.MysticGems;
import de.mysticgems.entity.MountPhantomEntity;
import de.mysticgems.gem.Ability;
import de.mysticgems.gem.Morphs;
import de.mysticgems.net.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PhantomEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class MysticGemsClient implements ClientModInitializer {
	private final Map<Ability, KeyBinding> keys = new EnumMap<>(Ability.class);

	@Override
	public void onInitializeClient() {
		KeyBinding.Category category = KeyBinding.Category.create(MysticGems.id("main"));
		for (Ability ability : Ability.values()) {
			keys.put(ability, KeyBindingHelper.registerKeyBinding(new KeyBinding(
					"key.mysticgems." + ability.name, InputUtil.Type.KEYSYM, defaultKey(ability), category)));
		}

		EntityRendererRegistry.register(ModContent.MOUNT_PHANTOM, PhantomEntityRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(Payloads.MorphMenu.ID, (payload, context) ->
				context.client().setScreen(new MorphScreen(payload.unlocked())));
		ClientPlayNetworking.registerGlobalReceiver(Payloads.TargetMenu.ID, (payload, context) ->
				context.client().setScreen(new TargetScreen(payload.ability(), payload.players())));
		ClientPlayNetworking.registerGlobalReceiver(Payloads.MorphSync.ID, (payload, context) -> {
			UUID uuid = UUID.fromString(payload.player());
			var type = payload.type().isEmpty() ? null : Morphs.parse(payload.type());
			if (type == null) Morphs.CLIENT.remove(uuid);
			else Morphs.CLIENT.put(uuid, type);
			MorphRender.refresh(context.client(), uuid);
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			Morphs.CLIENT.clear();
			MorphRender.clear();
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			MountPhantomEntity.descendInput = client.player != null && client.currentScreen == null
					&& client.options.sprintKey.isPressed();
			if (client.world != null) MorphRender.tick(client);
			keys.forEach((ability, key) -> {
				while (key.wasPressed()) {
					if (client.player != null && ClientPlayNetworking.canSend(Payloads.Use.ID)) {
						ClientPlayNetworking.send(new Payloads.Use(ability.key(), ""));
					}
				}
			});
		});
	}

	private static int defaultKey(Ability ability) {
		return switch (ability) {
			case MORPH -> GLFW.GLFW_KEY_R;
			case REVERT -> GLFW.GLFW_KEY_V;
			case TELEPORT -> GLFW.GLFW_KEY_G;
			case FIREBALL -> GLFW.GLFW_KEY_H;
			case LEAP -> GLFW.GLFW_KEY_J;
			case SPIT -> GLFW.GLFW_KEY_K;
			case EXPLODE -> GLFW.GLFW_KEY_N;
			case SUMMON -> GLFW.GLFW_KEY_B;
			case DISMOUNT -> GLFW.GLFW_KEY_Z;
			case SHRINK_SELF -> GLFW.GLFW_KEY_Y;
			case GROW_SELF -> GLFW.GLFW_KEY_U;
			case SHRINK_OTHER -> GLFW.GLFW_KEY_I;
			case GROW_OTHER -> GLFW.GLFW_KEY_O;
			case MIX -> GLFW.GLFW_KEY_M;
		};
	}
}
