package dev.rgb407.liquidglass.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private static final Map<Class<? extends ClientModule>, ClientModule> MODULES =
            new LinkedHashMap<>();

    private ModuleManager() {
    }

    public static void register(ClientModule module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }
        MODULES.put(module.getClass(), module);
    }

    public static List<ClientModule> getModules(ModuleCategory category) {
        List<ClientModule> result = new ArrayList<>();
        for (ClientModule module : MODULES.values()) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public static <T extends ClientModule> boolean isEnabled(Class<T> moduleClass) {
        ClientModule module = MODULES.get(moduleClass);
        return module != null && module.isEnabled();
    }
}
