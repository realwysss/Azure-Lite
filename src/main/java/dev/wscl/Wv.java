package dev.wscl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class Wv {
	static double x, y, z;
	static long t0 = -1;
	static final float DUR = 1700f;
	static final int SZ = new Std140SizeCalculator().putMat4f().putMat4f().putVec4().putVec4().putVec4().putVec4().get();
	static RenderPipeline pp;
	static MappableRingBuffer ub;

	public static void go() {
		var m = Minecraft.getInstance();
		if (m.player == null || m.level == null) return;
		x = m.player.getX();
		y = m.player.getY() + 0.9;
		z = m.player.getZ();
		t0 = System.currentTimeMillis();
	}

	public static void draw(Matrix4f view, Vec3 cam) {
	}

	static void init() {
		pp = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
				.withLocation(Identifier.fromNamespaceAndPath("azure", "pipeline/scan"))
				.withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
				.withFragmentShader(Identifier.fromNamespaceAndPath("azure", "post/scan"))
				.withSampler("DepthSampler")
				.withUniform("ScanInfo", UniformType.UNIFORM_BUFFER)
				.withBlend(BlendFunction.ADDITIVE)
				.build();
		ub = new MappableRingBuffer(() -> "azure scan ubo", 130, SZ);
		try {
			RenderSystem.getDevice().precompilePipeline(pp);
		} catch (Exception e) {
		}
	}

	public static void warm() {
		if (pp == null) init();
	}

	public static void post(Matrix4f rot, Matrix4f proj) {
		if (t0 < 0) return;
		float p = (System.currentTimeMillis() - t0) / DUR;
		if (p >= 1f) {
			t0 = -1;
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		if (pp == null) init();
		float e = 1f - (float) Math.pow(1f - p, 3);
		float a = p < 0.08f ? p / 0.08f : (float) Math.pow(1f - (p - 0.08f) / 0.92f, 1.4);
		int c = Rb.ac();
		Vec3 cp = mc.gameRenderer.getMainCamera().position();
		RenderTarget m = mc.getMainRenderTarget();
		CommandEncoder ce = RenderSystem.getDevice().createCommandEncoder();
		try (GpuBuffer.MappedView mv = ce.mapBuffer(ub.currentBuffer(), false, true)) {
			Std140Builder.intoBuffer(mv.data())
					.putMat4f(proj.invert(new Matrix4f()))
					.putMat4f(rot.invert(new Matrix4f()))
					.putVec4((float) (x - cp.x), (float) (y - cp.y), (float) (z - cp.z), 0.5f + e * 42f)
					.putVec4(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, a)
					.putVec4((float) (cp.x - Math.floor(cp.x)), (float) (cp.y - Math.floor(cp.y)), (float) (cp.z - Math.floor(cp.z)), 0f)
					.putVec4(0.45f + e * 0.5f, 3.5f, 0f, 0f);
		}
		try (RenderPass rp = ce.createRenderPass(() -> "azure scan", m.getColorTextureView(), OptionalInt.empty())) {
			rp.setPipeline(pp);
			RenderSystem.bindDefaultUniforms(rp);
			rp.setUniform("ScanInfo", ub.currentBuffer());
			rp.bindTexture("DepthSampler", m.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			rp.draw(0, 3);
		}
		ub.rotate();
	}
}
