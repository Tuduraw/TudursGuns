package com.example.tudursguns.client.mixin;

import com.example.tudursguns.client.render.ObjDefinedItemRenderer;
import com.example.tudursguns.client.render.ObjHandheldModelRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks this mod's OBJ items animated - inventories then draw them every frame instead of reusing
 * the first picture - while they would otherwise be pictured wrong: until their definition has
 * arrived and their textures have loaded (addon textures load a tick or two after they're first
 * drawn). Everything else that changes how they look (attachments, animation counters, ammo) is part
 * of the special renderer's argument, which inventories compare. Drawing every one of them every
 * frame would cost a full OBJ submission per item per frame. */
@Mixin(SpecialModelWrapper.class)
public abstract class SpecialItemModelAnimatedMixin<T> {

	@Shadow
	@Final
	private SpecialModelRenderer<T> specialRenderer;

	@Inject(method = "update", at = @At("TAIL"))
	private void tudursguns$drawEveryFrame(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver,
			ItemDisplayContext displayContext, ClientLevel world, ItemOwner heldItemContext, int seed, CallbackInfo ci) {
		boolean redraw = this.specialRenderer instanceof ObjHandheldModelRenderer weapon ? weapon.needsRedraw(stack)
				: this.specialRenderer instanceof ObjDefinedItemRenderer defined && defined.needsRedraw(stack);
		if (redraw) {
			state.setAnimated();
		}
	}
}
