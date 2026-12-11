package dev.wscl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.UUID;
import net.minecraft.client.Minecraft;

// Azure Lite: only links your Minecraft account to azureclient.dev (/azure link CODE)
public class Lic {
	public static volatile String msg = "";
	public static long last;

	public static boolean ok() {
		return false;
	}

	public static void tick() {
	}

	static String join() throws Exception {
		Minecraft m = Minecraft.getInstance();
		var u = m.getUser();
		String sid = UUID.randomUUID().toString().replace("-", "");
		m.services().sessionService().joinServer(u.getProfileId(), u.getAccessToken(), sid);
		return sid;
	}

	public static volatile String lk = "";

	public static void link(String code) {
		lk = "...";
		Thread t = new Thread(() -> {
			try {
				var u = Minecraft.getInstance().getUser();
				String sid = join();
				JsonObject o = JsonParser.parseString(Api.post("/lk_ok", "{\"name\":" + Api.q(u.getName()) + ",\"sid\":" + Api.q(sid) + ",\"code\":" + Api.q(code.trim().toUpperCase()) + "}")).getAsJsonObject();
				lk = o.has("ok") ? "linked, go back to the website" : "wrong or expired code";
			} catch (Throwable e) {
				lk = "wrong or expired code";
			}
		}, "azure-link");
		t.setDaemon(true);
		t.start();
	}
}
