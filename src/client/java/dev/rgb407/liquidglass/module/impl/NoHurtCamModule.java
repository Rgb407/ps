package dev.rgb407.liquidglass.module.impl;

import dev.rgb407.liquidglass.module.ClientModule;
import dev.rgb407.liquidglass.module.ModuleCategory;

public final class NoHurtCamModule extends ClientModule {
    public NoHurtCamModule() {
        super(
                "NoHurtCam",
                "Disables the camera tilt animation when the local player takes damage.",
                ModuleCategory.VISUAL
        );
    }
}
