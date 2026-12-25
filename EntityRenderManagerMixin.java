package de.mysticgems.client.mixin;

import de.mysticgems.client.MorphRender;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public abstract class EntityRenderManagerMixin {
	@Inject(method = "getAndUpdateRenderState", at = @At("HEAD"), cancellable = true)
	private void mysticgems$renderAsMob(Entity entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
		Entity fake = MorphRender.replacement(entity);
		if (fake != null) {
			cir.setReturnValue(((EntityRenderManager) (Object) this).getAndUpdateRenderState(fake, tickProgress));
		}
	}
}
