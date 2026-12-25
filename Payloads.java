package de.mysticgems.net;

import de.mysticgems.MysticGems;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public final class Payloads {
	private Payloads() {}

	/** Client -> Server: Fähigkeit auslösen; argument ist leer, eine Entity-ID oder eine Spieler-UUID. */
	public record Use(String ability, String argument) implements CustomPayload {
		public static final Id<Use> ID = new Id<>(MysticGems.id("use"));
		public static final PacketCodec<RegistryByteBuf, Use> CODEC = PacketCodec.tuple(
				PacketCodecs.STRING, Use::ability, PacketCodecs.STRING, Use::argument, Use::new);

		@Override
		public Id<Use> getId() {
			return ID;
		}
	}

	/** Server -> Client: Tiermenü öffnen, unlocked mit ';' getrennt. */
	public record MorphMenu(String unlocked) implements CustomPayload {
		public static final Id<MorphMenu> ID = new Id<>(MysticGems.id("morph_menu"));
		public static final PacketCodec<RegistryByteBuf, MorphMenu> CODEC = PacketCodec.tuple(
				PacketCodecs.STRING, MorphMenu::unlocked, MorphMenu::new);

		@Override
		public Id<MorphMenu> getId() {
			return ID;
		}
	}

	/** Server -> Client: Spielerauswahl; players = "uuid,name;uuid,name". */
	public record TargetMenu(String ability, String players) implements CustomPayload {
		public static final Id<TargetMenu> ID = new Id<>(MysticGems.id("target_menu"));
		public static final PacketCodec<RegistryByteBuf, TargetMenu> CODEC = PacketCodec.tuple(
				PacketCodecs.STRING, TargetMenu::ability, PacketCodecs.STRING, TargetMenu::players, TargetMenu::new);

		@Override
		public Id<TargetMenu> getId() {
			return ID;
		}
	}

	/** Server -> alle: Spieler ist verwandelt (type leer = normal). */
	public record MorphSync(String player, String type) implements CustomPayload {
		public static final Id<MorphSync> ID = new Id<>(MysticGems.id("morph_sync"));
		public static final PacketCodec<RegistryByteBuf, MorphSync> CODEC = PacketCodec.tuple(
				PacketCodecs.STRING, MorphSync::player, PacketCodecs.STRING, MorphSync::type, MorphSync::new);

		@Override
		public Id<MorphSync> getId() {
			return ID;
		}
	}
}
