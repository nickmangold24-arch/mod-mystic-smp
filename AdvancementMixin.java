package de.mysticgems.mixin;

import de.mysticgems.gem.GemManager;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancementTracker.class)
public abstract class AdvancementMixin {
	@Shadow
	private ServerPlayerEntity owner;

	@Shadow
	public abstract net.minecraft.advancement.AdvancementProgress getProgress(AdvancementEntry advancement);

	@Inject(method = "grantCriterion", at = @At("RETURN"))
	private void mysticgems$unlock(AdvancementEntry advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue() && getProgress(advancement).isDone()) {
			GemManager.onAdvancement(owner, advancement.id());
		}
	}
}
