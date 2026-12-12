package com.example.tudursguns.client.mixin;

import com.example.tudursvehiclemod.client.render.AddonTextureLoader;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Tudur's Vehicle Mod's addon texture index and the textures it has finished loading - see
 * render.TextureReadiness. remap = false: the vehicle mod's own fields. */
@Mixin(value = AddonTextureLoader.class, remap = false)
public interface AddonTextureLoaderAccessor {

	@Accessor("INDEX")
	static Map<Identifier, Path> tudursguns$index() {
		throw new AssertionError();
	}

	@Accessor("LOADED")
	static Set<Identifier> tudursguns$loaded() {
		throw new AssertionError();
	}
}
