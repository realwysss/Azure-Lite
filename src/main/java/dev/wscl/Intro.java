package dev.wscl;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;

public class Intro {
	public static long t0;
	public static boolean done;
	static boolean wb;
	static final float WM = 1.05f;
	static final float GROW = 1.25f;
	static final float END = 2.15f;
	static final int BG = 0x070A1E;
	static float lp;

	public static boolean on() {
		return !done && Cfg.c.lod && Cfg.gi("intro", 1) == 1;
	}

	public static void start(long at) {
		if (t0 == 0 && on()) t0 = at;
	}

	public static void skip() {
		if (t0 != 0 && t() < WM) t0 = Util.getMillis() - (long) (WM * 1000f);
	}

	public static float t() {
		if (t0 == 0) return 0f;
		return (Util.getMillis() - t0) / 1000f;
	}

	public static boolean busy() {
		return on() && t0 != 0 && t() < END;
	}

	public static long ui() {
		return t0 == 0 ? 0 : t0 + (long) (GROW * 1000f);
	}

	static float ez(float p) {
		p = Math.max(0f, Math.min(1f, p));
		return 1f - (1f - p) * (1f - p) * (1f - p);
	}

	static float eio(float p) {
		p = Math.max(0f, Math.min(1f, p));
		return p < 0.5f ? 4f * p * p * p : 1f - (float) Math.pow(-2f * p + 2f, 3) / 2f;
	}

	static int c(int rgb, float a) {
		return Vis.col(rgb, a);
	}

	static float sec() {
		return (Util.getMillis() % 1000000L) / 1000f;
	}

	static float bf(float th, float tt, float am) {
		return 1f + am * (0.07f * (float) Math.sin(3f * th + tt * 2.3f) + 0.045f * (float) Math.sin(5f * th - tt * 1.7f) + 0.03f * (float) Math.sin(7f * th + tt * 1.1f));
	}

	static void back(GuiGraphics g, int w, int h, float a) {
		float s = sec();
		int ac = Rb.ac();
		g.fill(0, 0, w, h, c(BG, a));
		g.fillGradient(0, 0, w, h, c(0x0C1233, 0.6f * a), c(BG, 0f));
		Vis.glow(g, Math.round(w * (0.3f + 0.08f * (float) Math.sin(s * 0.35f))), Math.round(h * (0.35f + 0.06f * (float) Math.cos(s * 0.3f))), w, h, ac, 0.16f * a);
		Vis.glow(g, Math.round(w * (0.72f + 0.07f * (float) Math.cos(s * 0.28f))), Math.round(h * (0.7f + 0.06f * (float) Math.sin(s * 0.4f))), w, h, 0x3247A2, 0.2f * a);
	}

	static void drop(GuiGraphics g, float cx, float cy, float rx, float ry, float tt, float am, int col, int rim) {
		int ya = (int) Math.floor(cy - ry * 1.25f);
		int yb = (int) Math.ceil(cy + ry * 1.25f);
		for (int y = ya; y < yb; y++) {
			float v = (y + 0.5f - cy) / ry;
			float vv = Math.max(-1f, Math.min(1f, v));
			float co = (float) Math.sqrt(1f - vv * vv);
			float fl = bf((float) Math.atan2(vv, -co), tt, am);
			float fr = bf((float) Math.atan2(vv, co), tt, am);
			float xl = fl * fl - v * v;
			float xr = fr * fr - v * v;
			if (xl <= 0f && xr <= 0f) continue;
			int l = Math.round(cx - (float) Math.sqrt(Math.max(0f, xl)) * rx);
			int r = Math.round(cx + (float) Math.sqrt(Math.max(0f, xr)) * rx);
			g.fill(l, y, r, y + 1, col);
			g.fill(l, y, l + 1, y + 1, rim);
			g.fill(r - 1, y, r, y + 1, rim);
		}
	}

	static void hole(GuiGraphics g, int w, int h, float cx, float cy, float rx, float ry, float tt, float am, int col, int rim, int glo) {
		int ya = (int) Math.floor(cy - ry * 1.25f);
		int yb = (int) Math.ceil(cy + ry * 1.25f);
		if (ya > 0) g.fill(0, 0, w, Math.min(h, ya), col);
		if (yb < h) g.fill(0, Math.max(0, yb), w, h, col);
		for (int y = Math.max(0, ya); y < Math.min(h, yb); y++) {
			float v = (y + 0.5f - cy) / ry;
			float vv = Math.max(-1f, Math.min(1f, v));
			float co = (float) Math.sqrt(1f - vv * vv);
			float fl = bf((float) Math.atan2(vv, -co), tt, am);
			float fr = bf((float) Math.atan2(vv, co), tt, am);
			float xl = fl * fl - v * v;
			float xr = fr * fr - v * v;
			if (xl <= 0f && xr <= 0f) {
				g.fill(0, y, w, y + 1, col);
				continue;
			}
			int l = Math.round(cx - (float) Math.sqrt(Math.max(0f, xl)) * rx);
			int r = Math.round(cx + (float) Math.sqrt(Math.max(0f, xr)) * rx);
			if (l > 0) g.fill(0, y, l, y + 1, col);
			if (r < w) g.fill(r, y, w, y + 1, col);
			g.fill(l, y, l + 2, y + 1, rim);
			g.fill(r - 2, y, r, y + 1, rim);
			g.fill(l + 2, y, l + 6, y + 1, glo);
			g.fill(r - 6, y, r - 2, y + 1, glo);
		}
	}

	public static void load(GuiGraphics g, float pr) {
		int w = g.guiWidth();
		int h = g.guiHeight();
		pr = Math.max(0f, Math.min(1f, pr));
		lp += (pr - lp) * 0.12f;
		back(g, w, h, 1f);
		int ac = Rb.ac();
		float s = sec();
		float br = 0.5f + 0.5f * (float) Math.sin(s * 2.2f);
		float cx = w / 2f;
		float cy = h / 2f - 8;
		float rr = 16f + 2f * br;
		Vis.glow(g, Math.round(cx), Math.round(cy), Math.round(rr * 7), Math.round(rr * 4), ac, 0.35f + 0.15f * br);
		drop(g, cx, cy, rr, rr, s, 1f, c(0x16205A, 0.95f), c(Vis.mix(ac, 0xFFFFFF, 0.5f), 0.55f));
		drop(g, cx - rr * 0.25f, cy - rr * 0.3f, rr * 0.35f, rr * 0.22f, s * 1.3f, 0.6f, c(0xFFFFFF, 0.12f), c(0xFFFFFF, 0.05f));
		int bw = 90;
		int by = Math.round(cy + rr + 22);
		g.fill(Math.round(cx - bw / 2f), by, Math.round(cx + bw / 2f), by + 1, c(0xFFFFFF, 0.1f));
		int fw = Math.round(bw * lp);
		g.fill(Math.round(cx - bw / 2f), by, Math.round(cx - bw / 2f) + fw, by + 1, c(Vis.mix(ac, 0xFFFFFF, 0.3f), 0.95f));
		Vis.glow(g, Math.round(cx - bw / 2f) + fw, by, 22, 10, ac, 0.8f);
	}

	static void word(GuiGraphics g, float cx, float cy, float t, float a) {
		if (a <= 0.01f) return;
		int ac = Rb.ac();
		String s = "Azure";
		float z = 34f;
		float tw = Rb.w(s, z);
		float x = cx - tw / 2f;
		Vis.glow(g, Math.round(cx), Math.round(cy), Math.round(tw * 2.6f), 90, ac, 0.35f * a);
		for (int i = 0; i < s.length(); i++) {
			String ch = String.valueOf(s.charAt(i));
			float q = ez((t - 0.1f - i * 0.07f) / 0.45f);
			Rb.ts(g, ch, x, cy - z * 0.55f + (1f - q) * 12f, z, 0xFFFFFF, q * a, true);
			x += Rb.w(ch, z);
		}
		String sb = "R E B O R N";
		float q = ez((t - 0.45f) / 0.4f);
		float sz = 8f;
		Rb.ts(g, sb, cx - Rb.w(sb, sz) / 2f, cy + z * 0.45f + (1f - q) * 6f, sz, Vis.mix(ac, 0xFFFFFF, 0.35f), q * a * 0.95f, true);
		float sw = ez((t - 0.55f) / 0.5f);
		if (sw > 0f && sw < 1f) {
			float sx = cx - tw / 2f - 20 + (tw + 40) * sw;
			Vis.glow(g, Math.round(sx), Math.round(cy), 40, 70, 0xFFFFFF, 0.25f * (1f - Math.abs(sw * 2f - 1f)) * a);
		}
	}

	public static void draw(GuiGraphics g) {
		if (t0 == 0 || !on()) return;
		float t = t();
		if (t >= END) {
			done = true;
			return;
		}
		if (!wb) {
			wb = true;
			g.blurBeforeThisStratum();
		}
		int w = g.guiWidth();
		int h = g.guiHeight();
		int ac = Rb.ac();
		float cx = w / 2f;
		float cy = h / 2f - 8;
		if (t < WM) {
			back(g, w, h, 1f);
			float dk = 1f - ez(t / 0.35f);
			if (dk > 0f) {
				float rr = 18f * dk;
				drop(g, cx, cy, rr, rr, sec(), 1f, c(0x16205A, 0.95f * dk), c(Vis.mix(ac, 0xFFFFFF, 0.5f), 0.55f * dk));
			}
			word(g, cx, cy, t, 1f);
			return;
		}
		float u = (t - WM) / (END - WM);
		float q = eio(u);
		float far = (float) Math.sqrt(w * w + h * h) / 2f + 30f;
		float rx = 6f + q * far * 1.25f;
		float ry = 6f + q * far * 1.1f;
		float am = 1f - q;
		float fa = 1f - ez(u * 1.6f);
		hole(g, w, h, cx, cy, rx, ry, t * 2f, am, c(BG, 1f), c(Vis.mix(ac, 0xFFFFFF, 0.55f), 0.9f * (0.3f + 0.7f * am)), c(ac, 0.35f * am));
		g.enableScissor(0, 0, w, h);
		word(g, cx, cy - q * 30f, 2f, fa);
		g.disableScissor();
	}
}
