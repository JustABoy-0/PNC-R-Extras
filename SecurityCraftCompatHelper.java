package net.mcreator.usefulmod;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class SecurityCraftCompatHelper {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean shouldBlockMixin(String configName, String mixinNameOrClass) {
        if (mixinNameOrClass == null) return false;
        if ("securitycraft.mixins.json".equals(configName)) {
            return mixinNameOrClass.endsWith("ChunkMapMixin");
        }
        if ("imm_ptl_compat.mixins.json".equals(configName)) {
            return mixinNameOrClass.startsWith("sodium.") || mixinNameOrClass.contains(".sodium.");
        }
        return false;
    }

    private static boolean isTargetMixinItem(String configName, Object item) {
        if (item == null) return false;
        if (item instanceof IMixinInfo info) {
            String cfg = info.getConfig() != null ? info.getConfig().getName() : configName;
            return shouldBlockMixin(cfg, info.getClassName());
        }
        String s = item.toString();
        if (s.contains("securitycraft.mixins.json:camera.ChunkMapMixin")) return true;
        if (s.contains("imm_ptl_compat.mixins.json:sodium.")) return true;
        return shouldBlockMixin(configName, s);
    }

    private static void neuterMixinInfo(String configName, Object obj) {
        if (obj instanceof IMixinInfo info) {
            String cfg = info.getConfig() != null ? info.getConfig().getName() : configName;
            if (shouldBlockMixin(cfg, info.getClassName())) {
                try {
                    Class<?> cls = info.getClass();
                    while (cls != null && cls != Object.class) {
                        for (Field f : cls.getDeclaredFields()) {
                            try {
                                f.setAccessible(true);
                                Object val = f.get(info);
                                if (val instanceof Collection<?> col && f.getName().toLowerCase().contains("target")) {
                                    col.clear();
                                }
                            } catch (Throwable ignored) {}
                        }
                        cls = cls.getSuperclass();
                    }
                    LOGGER.info("[useful_mod] Neutered targetClasses on {}:{}", cfg, info.getClassName());
                } catch (Throwable e) {
                    LOGGER.error("[useful_mod] Failed to neuter MixinInfo", e);
                }
            }
        }
    }

    private static void stripFromMixinConfig(IMixinConfig mixinConfig) {
        if (mixinConfig == null) return;
        String cfgName = mixinConfig.getName();
        if (!"securitycraft.mixins.json".equals(cfgName) && !"imm_ptl_compat.mixins.json".equals(cfgName)) {
            return;
        }
        try {
            Class<?> cls = mixinConfig.getClass();
            while (cls != null && cls != Object.class) {
                for (Field f : cls.getDeclaredFields()) {
                    try {
                        f.setAccessible(true);
                        Object val = f.get(mixinConfig);
                        if (val instanceof Collection<?> col) {
                            for (Object item : new ArrayList<>(col)) neuterMixinInfo(cfgName, item);
                            col.removeIf(item -> isTargetMixinItem(cfgName, item));
                        } else if (val instanceof Map<?, ?> map) {
                            for (Object mapVal : new ArrayList<>(map.values())) {
                                neuterMixinInfo(cfgName, mapVal);
                                if (mapVal instanceof Collection<?> subCol) {
                                    for (Object subItem : new ArrayList<>(subCol)) neuterMixinInfo(cfgName, subItem);
                                    subCol.removeIf(subItem -> isTargetMixinItem(cfgName, subItem));
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }
                cls = cls.getSuperclass();
            }
            LOGGER.info("[useful_mod] Cleaned incompatible mixins from {}", cfgName);
        } catch (Throwable e) {
            LOGGER.error("[useful_mod] Error purging {}", cfgName, e);
        }
    }

    public static void purgeSecurityCraftChunkMapMixin() {
        try {
            LOGGER.info("[useful_mod] Executing purgeSecurityCraftChunkMapMixin...");
            Object transformer = MixinEnvironment.getCurrentEnvironment().getActiveTransformer();
            if (transformer == null) {
                LOGGER.warn("[useful_mod] ActiveTransformer is null");
                return;
            }
            Class<?> tCls = transformer.getClass();
            while (tCls != null && tCls != Object.class) {
                for (Field tf : tCls.getDeclaredFields()) {
                    try {
                        tf.setAccessible(true);
                        Object processor = tf.get(transformer);
                        if (processor == null || !processor.getClass().getName().contains("MixinProcessor")) continue;

                        Class<?> pCls = processor.getClass();
                        while (pCls != null && pCls != Object.class) {
                            for (Field f : pCls.getDeclaredFields()) {
                                try {
                                    f.setAccessible(true);
                                    Object val = f.get(processor);
                                    if (val instanceof Iterable<?> it) {
                                        List<Object> snapshot = new ArrayList<>();
                                        for (Object item : it) snapshot.add(item);
                                        for (Object item : snapshot) {
                                            if (item instanceof Config c) stripFromMixinConfig(c.getConfig());
                                            else if (item instanceof IMixinConfig mc) stripFromMixinConfig(mc);
                                        }
                                    }
                                } catch (Throwable ignored) {}
                            }
                            pCls = pCls.getSuperclass();
                        }
                    } catch (Throwable ignored) {}
                }
                tCls = tCls.getSuperclass();
            }
        } catch (Throwable e) {
            LOGGER.error("[useful_mod] Failed to purge incompatible mixins", e);
        }
    }
}
