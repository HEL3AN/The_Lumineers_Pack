package hel3an.backpacklightplugin.system;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import hel3an.backpacklightplugin.components.BackpackLightData;

import java.util.Map;

import static hel3an.backpacklightplugin.BackpackLightPlugin.BACKPACK_LIGHT_DATA;

public class BackpackLightSystem {
    public enum LightMode {
        BRIGHT("bright", new ColorLight((byte)4, (byte)16, (byte)16, (byte)16)),
        NORMAL("normal", new ColorLight((byte)4, (byte)8, (byte)8, (byte)8)),
        DIM("dim", new ColorLight((byte)4, (byte)4, (byte)4, (byte)4)),
        NONE("none", new ColorLight((byte)0, (byte)0, (byte)0, (byte)0));

        public final String id;
        public final ColorLight light;

        LightMode(String id, ColorLight light) {
            this.id = id;
            this.light = light;
        }

        public static LightMode fromId(String id) {
            return BY_ID.getOrDefault(id, NORMAL);
        }

        public static String findModeIndex(ColorLight current) {
            for (int i = 0; i < LightMode.values().length; i++) {
                if (current == LightMode.values()[i].light) {
                    return LightMode.values()[i].id;
                }
            }
            return "normal"; // normal
        }

        private static final java.util.Map<String, LightMode> BY_ID =
                java.util.Arrays.stream(values())
                        .collect(java.util.stream.Collectors.toMap(m -> m.id, m -> m));
    }


    public static void applyPlayerLight(Player player) {
        ComponentType<EntityStore, DynamicLight> componentType = DynamicLight.getComponentType();
        if (player.getReference() != null && player.getReference().isValid()) {
            Store<EntityStore> store = player.getReference().getStore();

            BackpackLightData saved = store.ensureAndGetComponent(player.getReference(), BACKPACK_LIGHT_DATA);
            String modeId = saved.getMode();
            BackpackLightSystem.LightMode mode = BackpackLightSystem.LightMode.fromId(modeId);

            DynamicLight existing = (DynamicLight) store.getComponent(player.getReference(), componentType);

            if (existing == null) {
                store.addComponent(player.getReference(), componentType, new DynamicLight(mode.light));
            } else {
                existing.setColorLight(mode.light);
            }
        }
    }

    public static void changePlayerLight(Player player, LightMode lightMode) {
        ComponentType<EntityStore, DynamicLight> componentType = DynamicLight.getComponentType();
        if (player.getReference() != null && player.getReference().isValid()) {
            Store<EntityStore> store = player.getReference().getStore();

            BackpackLightData saved = store.ensureAndGetComponent(player.getReference(), BACKPACK_LIGHT_DATA);

            DynamicLight existing = (DynamicLight) store.getComponent(player.getReference(), componentType);

            if (existing != null) {
                existing.setColorLight(lightMode.light);
                saved.setMode(lightMode.id);
            } else if (lightMode.id != LightMode.NONE.id) {
                applyPlayerLight(player);
                existing = (DynamicLight) store.getComponent(player.getReference(), componentType);
                existing.setColorLight(lightMode.light);
                saved.setMode(LightMode.NORMAL.id);
            }
        }
    }
}
