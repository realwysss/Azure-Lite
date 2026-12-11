package dev.wscl;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import net.minecraft.client.Minecraft;

public class Mk {
	static final HashMap<String, Boolean> dn = new HashMap<>();

	static int key(Mod m) {
		return Cfg.gi("mk." + m.id, -1);
	}

	static boolean hold(Mod m) {
		return Cfg.gi("mh." + m.id, 0) == 1;
	}

	static String nm(Mod m) {
		int k = key(m);
		return k < 0 ? "NONE" : InputConstants.Type.KEYSYM.getOrCreate(k).getDisplayName().getString().toUpperCase();
	}

	static boolean wrm;

	static void tick(Minecraft mc) {
		if (mc.player == null) return;
		if (!wrm) {
			wrm = true;
			Rb.warm();
		}
		for (Mod m : Mod.ALL) {
			int k = key(m);
			if (k < 0 || Rb.lk(m)) continue;
			boolean d = mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), k);
			boolean was = dn.getOrDefault(m.id, false);
			if (d == was) continue;
			dn.put(m.id, d);
			if (hold(m)) m.put(d);
			else if (d) {
				m.put(!m.on.getAsBoolean());
				Cfg.sv();
			}
		}
	}
}
