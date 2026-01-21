package hel3an.backpacklightplugin.system;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class BackpackLightSystem {
    private static ColorLight DEFAULT_LIGHT = new ColorLight(
            (byte) 4,
            (byte) 10,
            (byte) 10,
            (byte) 10
    );

    public static void applyPlayerLight(Player player) {
        ComponentType<EntityStore, DynamicLight> componentType = DynamicLight.getComponentType();
        if (player.getReference() != null && player.getReference().isValid()) {
            Store<EntityStore> store = player.getReference().getStore();
            DynamicLight existing = (DynamicLight) store.getComponent(player.getReference(), componentType);

            if (existing == null) {
                store.addComponent(player.getReference(), componentType, new DynamicLight(DEFAULT_LIGHT));
            } else {
                existing.setColorLight(DEFAULT_LIGHT);
            }
        }
    }
}
