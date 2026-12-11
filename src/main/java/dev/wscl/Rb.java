package dev.wscl;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

// shared text + colour helpers (the full menu is not part of Azure Lite)
public class Rb {
	static final Style FM = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("azure", "rb")));
	static final Style FB = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("azure", "rbb")));

	static Component cp(String t, float z) {
		return Component.literal(t).withStyle(z >= 8f ? FB : FM);
	}

	static int w(String t, float z) {
		return Math.round(net.minecraft.client.Minecraft.getInstance().font.width(cp(t, z)) * z / 10f);
	}

	static void ts(GuiGraphics g, String t, float x, float y, float z, int c, float a) {
		ts(g, t, x, y, z, c, a, z >= 8f);
	}

	static void ts(GuiGraphics g, String t, float x, float y, float z, int c, float a, boolean b) {
		if (t.isEmpty() || a <= 0.01f) return;
		var p = g.pose();
		p.pushMatrix();
		p.translate(x, y);
		p.scale(z / 10f, z / 10f);
		g.drawString(net.minecraft.client.Minecraft.getInstance().font, Component.literal(t).withStyle(b ? FB : FM), 0, 0, Ui.al(c, a), false);
		p.popMatrix();
	}

	static void tsp(GuiGraphics g, String t, float x, float y, float z, float sp, int c, float a) {
		for (char ch2 : t.toCharArray()) {
			String s = String.valueOf(ch2);
			ts(g, s, x, y, z, c, a, false);
			x += Math.round(net.minecraft.client.Minecraft.getInstance().font.width(Component.literal(s).withStyle(FM)) * z / 10f) + sp;
		}
	}

	static void cx(GuiGraphics g, String t, int x, int y, int c, float a) {
		ts(g, t, x - w(t, 9f) / 2f, y, 9f, c, a);
	}

	static String fit(String t, int max) {
		return fit(t, max, 9f);
	}

	static String fit(String t, int max, float z) {
		if (w(t, z) <= max) return t;
		String o = t;
		while (o.length() > 1 && w(o + "...", z) > max) o = o.substring(0, o.length() - 1);
		return o + "...";
	}

	static int ac() {
		return dev.wysl.Thm.get() & 0xFFFFFF;
	}

	static boolean lk(Mod m) {
		return m.pd && !Tier.paid();
	}

	static void warm() {
		try {
			RbG.ld();
			Wv.warm();
			Bg.grab();
		} catch (Throwable e) {
		}
	}
}
