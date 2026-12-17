package dev.rgb407.liquidglass.mixin;

import dev.rgb407.liquidglass.module.ModuleManager;
import dev.rgb407.liquidglass.module.impl.NoHurtCamModule;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void liquidglass$disableHurtCamera(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (ModuleManager.isEnabled(NoHurtCamModule.class)) {
            ci.cancel();
        }
    }
}
