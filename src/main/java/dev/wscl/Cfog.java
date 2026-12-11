package dev.wscl;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.level.Level;

public class Cfog {
	public static void fix(int k, FogData d, ClientLevel l, float rd) {
		if (k == 0) {
			if (!Mod.live("nfog") || l == null || l.dimension() != Level.NETHER) return;
			float f = Cfg.gi("nfog.ds", 100) / 100f;
			d.environmentalStart = Math.max(d.environmentalStart, rd * 0.6f * f);
			d.environmentalEnd = Math.max(d.environmentalEnd, rd * 1.4f * f);
			return;
		}
		if (!Mod.live("clrliq")) return;
		float f = Cfg.gi("clrliq.ds", 100) / 100f;
		if (k == 1 && Cfg.gi("clrliq.wt", 1) == 1) {
			d.environmentalStart = Math.max(d.environmentalStart, rd * 0.35f * f);
			d.environmentalEnd = Math.max(d.environmentalEnd, rd * f);
		}
		if (k == 2 && Cfg.gi("clrliq.lv", 1) == 1) {
			d.environmentalStart = Math.max(d.environmentalStart, 2f * f);
			d.environmentalEnd = Math.max(d.environmentalEnd, 28f * f);
		}
	}
}
