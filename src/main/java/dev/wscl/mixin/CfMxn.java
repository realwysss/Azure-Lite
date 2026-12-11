package dev.wscl.mixin;

import dev.wscl.Cfog;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AtmosphericFogEnvironment.class, WaterFogEnvironment.class, LavaFogEnvironment.class})
public abstract class CfMxn {
	@Inject(method = "setupFog", at = @At("TAIL"))
	private void cf(FogData d, Camera c, ClientLevel l, float rd, DeltaTracker dt, CallbackInfo ci) {
		Object o = this;
		Cfog.fix(o instanceof WaterFogEnvironment ? 1 : o instanceof LavaFogEnvironment ? 2 : 0, d, l, rd);
	}
}
