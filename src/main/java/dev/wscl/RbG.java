package dev.wscl;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.SourceFactor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class RbG {
	static final Identifier MK = Identifier.fromNamespaceAndPath("azure", "rb_mask");
	static final Identifier GR = Identifier.fromNamespaceAndPath("azure", "rb_grain");
	static RenderPipeline MUL;
	static int st;

	static boolean ld() {
		if (st != 0) return st == 1;
		st = 2;
		try (var in = RbG.class.getResourceAsStream("/assets/azure/textures/gui/rr.png")) {
			NativeImage im = NativeImage.read(in);
			for (int y = 0; y < im.getHeight(); y++)
				for (int x = 0; x < im.getWidth(); x++) {
					int a = (im.getPixel(x, y) >>> 24) & 255;
					im.setPixel(x, y, 0xFF000000 | a << 16 | a << 8 | a);
				}
			Minecraft.getInstance().getTextureManager().register(MK, Fx.lt("azure rb mask", im));
			NativeImage gn = new NativeImage(128, 128, false);
			java.util.Random rn = new java.util.Random(7);
			for (int y = 0; y < 128; y++)
				for (int x = 0; x < 128; x++) {
					int v = rn.nextInt(256);
					gn.setPixel(x, y, 0xFF000000 | v << 16 | v << 8 | v);
				}
			Minecraft.getInstance().getTextureManager().register(GR, Fx.lt("azure rb grain", gn));
			MUL = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath("azure", "pipeline/rb_mul"))
					.withBlend(new BlendFunction(SourceFactor.ZERO, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ZERO, DestFactor.ONE))
					.build();
			try {
				com.mojang.blaze3d.systems.RenderSystem.getDevice().precompilePipeline(MUL);
			} catch (Exception e) {
			}
			st = 1;
		} catch (Throwable e) {
			Sv.lg("rb glass failed: " + e);
		}
		return st == 1;
	}

	static void mul(GuiGraphics g, int x, int y, int w, int h, int r, float tr, float tg, float tb) {
		if (!ld() || w <= 0 || h <= 0) return;
		nine(g, x, y, w, h, r, 0xFF000000 | Math.round((1f - tr) * 255) << 16 | Math.round((1f - tg) * 255) << 8 | Math.round((1f - tb) * 255));
	}

	static void glass(GuiGraphics g, int x, int y, int w, int h, int r, int tn, float k, int fe) {
		float tr = ((tn >> 16) & 255) / 255f;
		float tg = ((tn >> 8) & 255) / 255f;
		float tb = (tn & 255) / 255f;
		tr = 1f - (1f - tr) * k;
		tg = 1f - (1f - tg) * k;
		tb = 1f - (1f - tb) * k;
		int n = Math.max(1, fe);
		float e = 1f / n;
		for (int i = 0; i < n; i++) mul(g, x + i, y + i, w - 2 * i, h - 2 * i, Math.max(2, r - i), (float) Math.pow(tr, e), (float) Math.pow(tg, e), (float) Math.pow(tb, e));
	}

	static void grain(GuiGraphics g, int x, int y, int w, int h, float a) {
		if (!ld() || a <= 0.005f) return;
		var p = g.pose();
		p.pushMatrix();
		p.translate(x, y);
		p.scale(0.5f, 0.5f);
		for (int ty = 0; ty < h * 2; ty += 128)
			for (int tx = 0; tx < w * 2; tx += 128) {
				int bw = Math.min(128, w * 2 - tx);
				int bh = Math.min(128, h * 2 - ty);
				g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GR, tx, ty, 0f, 0f, bw, bh, bw, bh, 128, 128, Ui.al(0xFFFFFF, a));
			}
		p.popMatrix();
	}

	static void nine(GuiGraphics g, int x, int y, int w, int h, int cd, int c) {
		int n = 96;
		int cs = 32;
		cd = Math.max(1, Math.min(cd, Math.min(w, h) / 2));
		int m = n - 2 * cs;
		int iw = w - 2 * cd;
		int ih = h - 2 * cd;
		g.blit(MUL, MK, x, y, 0f, 0f, cd, cd, cs, cs, n, n, c);
		g.blit(MUL, MK, x + w - cd, y, n - cs, 0f, cd, cd, cs, cs, n, n, c);
		g.blit(MUL, MK, x, y + h - cd, 0f, n - cs, cd, cd, cs, cs, n, n, c);
		g.blit(MUL, MK, x + w - cd, y + h - cd, n - cs, n - cs, cd, cd, cs, cs, n, n, c);
		if (iw > 0) {
			g.blit(MUL, MK, x + cd, y, cs, 0f, iw, cd, m, cs, n, n, c);
			g.blit(MUL, MK, x + cd, y + h - cd, cs, n - cs, iw, cd, m, cs, n, n, c);
		}
		if (ih > 0) {
			g.blit(MUL, MK, x, y + cd, 0f, cs, cd, ih, cs, m, n, n, c);
			g.blit(MUL, MK, x + w - cd, y + cd, n - cs, cs, cd, ih, cs, m, n, n, c);
		}
		if (iw > 0 && ih > 0) g.blit(MUL, MK, x + cd, y + cd, cs, cs, iw, ih, m, m, n, n, c);
	}
}
