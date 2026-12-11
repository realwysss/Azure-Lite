package dev.wscl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

public class Bg extends AbstractTexture {
	static final Identifier ID = Identifier.fromNamespaceAndPath("azure", "rb_bg");
	static Bg me;
	static int w, h;
	static boolean bad;

	static boolean grab() {
		if (bad) return false;
		try {
			Minecraft m = Minecraft.getInstance();
			GpuTexture src = m.getMainRenderTarget().getColorTexture();
			if (src == null) return false;
			int sw = src.getWidth(0);
			int sh = src.getHeight(0);
			var d = RenderSystem.getDevice();
			if (me == null || sw != w || sh != h) {
				Bg b = new Bg();
				b.texture = d.createTexture("azure rb bg", GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST, TextureFormat.RGBA8, sw, sh, 1, 1);
				b.textureView = d.createTextureView(b.texture);
				b.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
				m.getTextureManager().register(ID, b);
				me = b;
				w = sw;
				h = sh;
			}
			d.createCommandEncoder().copyTextureToTexture(src, me.texture, 0, 0, 0, 0, 0, sw, sh);
			return true;
		} catch (Throwable e) {
			bad = true;
			Sv.lg("rb bg grab failed: " + e);
			return false;
		}
	}
}
