package dev.wscl;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class Sx {
	static int tk;
	static String last;
	static boolean ps;
	static final String[] MK = {"key.azure.", "key.blurreborn", "key.frametrim", "key.glowlib", "key.hitcolor", "key.hitglow", "key.itemsopacity", "key.klfx", "key.nobounce", "key.noeb", "key.ogfog", "key.oldpotions", "key.snprb", "key.sprswp", "key.tuffbright", "key.tuffglint", "key.totemparticleglow", "key.anchorglow", "key.crystalglow", "key.xpglow"};

	static boolean mine(String n) {
		if (n.equals("key.azure.open")) return false;
		for (String p : MK) if (n.startsWith(p)) return true;
		return false;
	}

	public static void tick(Minecraft m) {
		if (m.options == null) return;
		if (last == null) last = Cfg.js();
		if (Cfg.gi("kbreset", 0) == 0) {
			for (KeyMapping k : m.options.keyMappings) if (mine(k.getName())) k.setKey(InputConstants.UNKNOWN);
			KeyMapping.resetMapping();
			m.options.save();
			Cfg.si("kbreset", 1);
			Cfg.sv();
		}
		if (Cfg.gi("fx108", 0) == 0) {
			java.util.Set<String> rs = java.util.Set.of("nopd", "nosd", "wcrys", "wanch");
			for (Mod d : Mod.ALL) {
				try {
					if ((d.ct == 4 || rs.contains(d.id)) && d.on.getAsBoolean()) d.set.accept(false);
				} catch (Throwable e) {
				}
			}
			dev.tpgl.Cfg.c.pc = false;
			dev.tpgl.Cfg.sv();
			Cfg.si("fx108", 1);
			Cfg.sv();
		}
		if (Cfg.gi("tg0", 0) == 0) {
			Mods.tgSet(false);
			Cfg.si("tg0", 1);
			Cfg.sv();
		}
		if (!ps && m.getOverlay() == null) {
			ps = true;
			Tx.sync();
			Mods.init();
			Ic.ld();
		}
		if (++tk % 10 == 0) step((int) (tk / 10 % 20));
	}

	static final com.google.gson.Gson G = new com.google.gson.Gson();
	static final java.util.Map<Class<?>, String> SNAP = new java.util.HashMap<>();

	static void sv(Class<?> k, String f, Runnable save, boolean force) {
		String j = "";
		try {
			java.lang.reflect.Field fd = k.getDeclaredField(f);
			fd.setAccessible(true);
			j = G.toJson(fd.get(null));
		} catch (Throwable e) {
			j = "";
		}
		if (!force && !j.isEmpty() && j.equals(SNAP.get(k))) return;
		SNAP.put(k, j);
		save.run();
	}

	static void all() {
		all(false);
	}

	static void step(int i) {
		if (i == 0) {
			Cfg.si("acc", dev.wysl.Thm.get() & 0xFFFFFF);
			String j = Cfg.js();
			if (!j.equals(last)) {
				last = j;
				Cfg.sv();
			}
			return;
		}
		Object[] e = SV[i - 1];
		sv((Class<?>) e[0], (String) e[1], (Runnable) e[2], false);
	}

	static final Object[][] SV = {
			{dev.angl.Cfg.class, "c", (Runnable) dev.angl.Cfg::sv},
			{dev.blrb.Cfg.class, "c", (Runnable) dev.blrb.Cfg::sv},
			{dev.crgl.Cfg.class, "c", (Runnable) dev.crgl.Cfg::sv},
			{dev.frbs.Cfg.class, "c", (Runnable) dev.frbs.Cfg::save},
			{dev.frtr.Cfg.class, "c", (Runnable) dev.frtr.Cfg::sv},
			{dev.htcl.Cfg.class, "c", (Runnable) dev.htcl.Cfg::sv},
			{dev.htgl.Cfg.class, "c", (Runnable) dev.htgl.Cfg::sv},
			{dev.itop.Cfg.class, "c", (Runnable) dev.itop.Cfg::sv},
			{dev.klfx.Cfg.class, "c", (Runnable) dev.klfx.Cfg::sv},
			{dev.nobn.Cfg.class, "c", (Runnable) dev.nobn.Cfg::sv},
			{dev.noeb.Cfg.class, "c", (Runnable) dev.noeb.Cfg::sv},
			{dev.ogfg.Cfg.class, "c", (Runnable) dev.ogfg.Cfg::sv},
			{dev.oldp.Cfg.class, "c", (Runnable) dev.oldp.Cfg::sv},
			{dev.tfbr.Cfg.class, "c", (Runnable) dev.tfbr.Cfg::sv},
			{dev.tfgl.Cfg.class, "c", (Runnable) dev.tfgl.Cfg::sv},
			{dev.tpgl.Cfg.class, "c", (Runnable) dev.tpgl.Cfg::sv},
			{dev.xpgl.Cfg.class, "c", (Runnable) dev.xpgl.Cfg::sv},
			{dev.snprb.cfg.class, "c", (Runnable) dev.snprb.cfg::sv},
			{hits.fire.Config.class, "now", (Runnable) hits.fire.Config::save}
	};

	static void all(boolean force) {
		for (Object[] e : SV) sv((Class<?>) e[0], (String) e[1], (Runnable) e[2], force);
	}

	public static void stop() {
		Cfg.sv();
		all(true);
	}
}
