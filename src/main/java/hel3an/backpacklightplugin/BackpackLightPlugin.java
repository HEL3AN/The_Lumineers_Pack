package hel3an.backpacklightplugin;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.data.UniqueItemUsagesComponent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import javax.annotation.Nonnull;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import hel3an.backpacklightplugin.commands.BackpackLightSettingsCommand;
import hel3an.backpacklightplugin.components.BackpackLightData;
import hel3an.backpacklightplugin.iteractions.BackpackLightIteraction;
import hel3an.backpacklightplugin.system.BackpackLightSystem;

import java.util.logging.Level;


public class BackpackLightPlugin extends JavaPlugin {

    public BackpackLightPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    public static ComponentType<EntityStore, BackpackLightData> BACKPACK_LIGHT_DATA;

    protected void setup() {
        super.setup();
        BACKPACK_LIGHT_DATA = getEntityStoreRegistry().registerComponent(
                BackpackLightData.class,
                "BackpackLightData",
                BackpackLightData.CODEC
        );
        this.getCommandRegistry().registerCommand(new BackpackLightSettingsCommand());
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
