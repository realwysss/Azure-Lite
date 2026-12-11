package dev.wscl.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wscl.Lv;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItMxn {
	private static boolean thin(BakedQuad q) {
		float lo = 9f, hi = -9f;
		for (int k = 0; k < 4; k++) {
			float v = q.position(k).z();
			lo = Math.min(lo, v);
			hi = Math.max(hi, v);
		}
		return lo > 0.44f && hi < 0.56f;
	}

	@Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
	private static void hd(ItemDisplayContext cx, PoseStack ps, MultiBufferSource bs, int light, int ov, int[] tn, List<BakedQuad> qs, RenderType rt, ItemStackRenderState.FoilType ft, CallbackInfo ci) {
		if (Lv.inhd) return;
		List<BakedQuad> rest = null;
		for (int i = 0; i < qs.size(); i++) {
			BakedQuad q = qs.get(i);
			boolean z = q.direction().getAxis() == net.minecraft.core.Direction.Axis.Z;
			boolean drop = !z && q.sprite().contents().width() > 16 && thin(q);
			Identifier h = z ? Lv.HD.get(q.sprite().contents().name()) : null;
			if (h == null && !drop) continue;
			if (rest == null) {
				rest = new ArrayList<>();
				for (int k = 0; k < i; k++) rest.add(qs.get(k));
			}
			if (h != null) {
				int col = q.isTinted() && q.tintIndex() < tn.length ? tn[q.tintIndex()] : -1;
				Lv.quad(ps.last(), bs.getBuffer(RenderTypes.itemEntityTranslucentCull(h)), q, col, light, ov);
			}
		}
		if (rest == null) return;
		for (int i = rest.size(); i < qs.size(); i++) {
			BakedQuad q = qs.get(i);
			boolean z = q.direction().getAxis() == net.minecraft.core.Direction.Axis.Z;
			if (!z && q.sprite().contents().width() > 16 && thin(q)) continue;
			if (z && Lv.HD.containsKey(q.sprite().contents().name())) continue;
			rest.add(q);
		}
		Lv.inhd = true;
		try {
			ItemRenderer.renderItem(cx, ps, bs, light, ov, tn, rest, rt, ft);
		} finally {
			Lv.inhd = false;
		}
		ci.cancel();
	}
}
