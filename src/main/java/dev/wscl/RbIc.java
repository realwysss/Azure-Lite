package dev.wscl;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class RbIc {
	static final Identifier TX = Identifier.fromNamespaceAndPath("azure", "rb_icons_lin");
	static final Map<String, Integer> IX = Map.ofEntries(Map.entry("sword", 0), Map.entry("c_hud", 1), Map.entry("eye", 2), Map.entry("c_player", 3), Map.entry("star", 4), Map.entry("folder", 5), Map.entry("brush", 6), Map.entry("sliders", 7), Map.entry("layers", 8), Map.entry("gear", 9), Map.entry("warn", 10), Map.entry("info", 11), Map.entry("search", 12), Map.entry("bell", 13), Map.entry("x", 14), Map.entry("lock", 15), Map.entry("plus", 16), Map.entry("download", 17), Map.entry("list", 18), Map.entry("trash", 19), Map.entry("chev", 20), Map.entry("check", 21));
	static int st;

	static boolean ld() {
		if (st != 0) return st == 1;
		st = 2;
		try (var in = RbIc.class.getResourceAsStream("/assets/azure/textures/gui/rb_icons.png")) {
			Minecraft.getInstance().getTextureManager().register(TX, Fx.lt("azure rb icons", NativeImage.read(in)));
			st = 1;
		} catch (Throwable e) {
		}
		return st == 1;
	}

	public static boolean dr(GuiGraphics g, String id, int cx, int cy, int size, int c) {
		Integer i = IX.get(id);
		if (i == null || !ld()) return false;
		int s = Math.round(size * 1.15f);
		g.blit(RenderPipelines.GUI_TEXTURED, TX, cx - s / 2, cy - s / 2, (i % 8) * 96f, (i / 8) * 96f, s, s, 96, 96, 768, 288, c);
		return true;
	}
}
