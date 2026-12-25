package de.mysticgems.mixin;

import de.mysticgems.gem.Gem;
import de.mysticgems.gem.GemManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Die Netherit-Hacke entsteht am Schmiedetisch. */
@Mixin(SmithingScreenHandler.class)
public abstract class SmithingMixin {
	@Inject(method = "onTakeOutput", at = @At("HEAD"))
	private void mysticgems$netheriteHoe(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
		if (player instanceof ServerPlayerEntity server && stack.isOf(Items.NETHERITE_HOE)) {
			GemManager.unlock(server, Gem.RED);
		}
	}
}
