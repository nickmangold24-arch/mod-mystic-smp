package de.mysticgems.mixin;

import de.mysticgems.gem.Morphs;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
	private void mysticgems$morphSize(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
		if ((Object) this instanceof PlayerEntity player && pose != EntityPose.SLEEPING) {
			EntityType<?> type = Morphs.of(player);
			if (type != null) cir.setReturnValue(type.getDimensions().scaled(player.getScale()));
		}
	}

	@Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
	private void mysticgems$spiderClimb(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof PlayerEntity player && player.horizontalCollision && Morphs.is(player, Morphs.CLIMBING)) {
			cir.setReturnValue(true);
		}
	}
}
