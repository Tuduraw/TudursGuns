package com.example.tudursguns.client.render;

import com.example.tudursguns.client.mixin.AddonTextureLoaderAccessor;
import net.minecraft.resources.Identifier;

/** Whether a texture can be drawn as it will finally look. Textures from addon folders
 * (tudursvehiclemod-addons/) are loaded by Tudur's Vehicle Mod a tick or two after something first
 * draws with them; until then they draw untextured. Resource-pack textures are always ready. */
public final class TextureReadiness {

	private TextureReadiness() {
	}

	public static boolean isReady(Identifier texture) {
		return texture == null || !AddonTextureLoaderAccessor.tudursguns$index().containsKey(texture)
				|| AddonTextureLoaderAccessor.tudursguns$loaded().contains(texture);
	}
}
