package dev.wscl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

public class Rec {
	public static volatile Path dir;
	public static volatile int fps = 30;
	public static volatile int ds = 2;
	static long last;
	static final AtomicInteger busy = new AtomicInteger();
	static final ExecutorService EX = Executors.newFixedThreadPool(3, r -> {
		Thread t = new Thread(r, "azure-rec");
		t.setDaemon(true);
		return t;
	});

	public static void frame() {
		Path d = dir;
		if (d == null) return;
		long n = System.currentTimeMillis();
		if (n - last < 1000 / fps || busy.get() > 12) return;
		last = n;
		busy.incrementAndGet();
		try {
			Files.createDirectories(d);
			Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget(), ds, img -> EX.submit(() -> {
				try {
					img.writeToFile(d.resolve(String.format("%013d.png", n)));
				} catch (Throwable e) {
				} finally {
					img.close();
					busy.decrementAndGet();
				}
			}));
		} catch (Throwable e) {
			busy.decrementAndGet();
		}
	}
}
