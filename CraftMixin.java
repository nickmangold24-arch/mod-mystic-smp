package de.mysticgems.mixin;

import de.mysticgems.gem.Gem;
import de.mysticgems.gem.GemManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Falls ein Datapack die Netherit-Hacke an der Werkbank craftbar macht. */
@Mixin(ItemStack.class)
public abstract class CraftMixin {
	@Inject(method = "onCraftByPlayer", at = @At("HEAD"))
	private void mysticgems$netheriteHoe(PlayerEntity player, int amount, CallbackInfo ci) {
		if (player instanceof ServerPlayerEntity server && ((ItemStack) (Object) this).isOf(Items.NETHERITE_HOE)) {
			GemManager.unlock(server, Gem.RED);
		}
	}
}
