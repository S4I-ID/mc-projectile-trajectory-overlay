package s4i.pto.utils;

import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

public class ModUtils {
    /**
     * Checks the Fabric API if certain mod is loaded
     */
    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static <T, V> boolean isClassOrSuperClass(T toCheck, Class<V> clas) {
        return clas.isAssignableFrom(toCheck.getClass());
    }

    public static <T> boolean isInClassesOrSuperClasses(T toCheck, List<Class<?>> list) {
        for (Class<?> clas : list) {
            if (clas.isAssignableFrom(toCheck.getClass())) {
                return true;
            }
        }
        return false;
    }
}
