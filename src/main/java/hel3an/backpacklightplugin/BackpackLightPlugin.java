package hel3an.backpacklightplugin;

import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.data.UniqueItemUsagesComponent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import javax.annotation.Nonnull;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import hel3an.backpacklightplugin.iteractions.BackpackLightIteraction;
import hel3an.backpacklightplugin.system.BackpackLightSystem;

import java.util.logging.Level;


public class BackpackLightPlugin extends JavaPlugin {

    public BackpackLightPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    protected void setup() {
        getEventRegistry().registerGlobal(PlayerReadyEvent.class, event -> {
            Player player = event.getPlayer();
            assert player != null;

            Store<EntityStore> playerStore = player.getReference().getStore();
            assert playerStore != null;

            PlayerRef playerRef = playerStore.getComponent(event.getPlayerRef(), PlayerRef.getComponentType());
            assert playerRef != null;

            UniqueItemUsagesComponent uniqueItemUsagesComponent = playerStore.getComponent(player.getReference(), UniqueItemUsagesComponent.getComponentType());
            assert uniqueItemUsagesComponent != null;

            if (uniqueItemUsagesComponent.hasUsedUniqueItem("Upgrade_Backpack_Light")) {
                BackpackLightSystem.applyPlayerLight(player);
            }
        });

        Interaction.CODEC.register("BackpackLightIteraction", BackpackLightIteraction.class, BackpackLightIteraction.CODEC);

        getLogger().at(Level.INFO).log("Plugin setup complete!");
    }
}
