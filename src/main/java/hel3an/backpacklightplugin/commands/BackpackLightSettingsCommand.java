package hel3an.backpacklightplugin.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.commands.player.inventory.InventorySeeCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.ParseResult;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.SingleArgumentType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.data.UniqueItemUsagesComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import hel3an.backpacklightplugin.components.BackpackLightData;
import hel3an.backpacklightplugin.pages.SettingPage;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class BackpackLightSettingsCommand extends AbstractCommand {

    public BackpackLightSettingsCommand() {
        super("backpack_light_settings", "", false);
        this.setPermissionGroup(GameMode.Adventure);
    }

    @Nullable
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        CommandSender sender = context.sender();
        if (sender instanceof Player) {
            Player player = (Player)sender;
            Ref<EntityStore> ref = player.getReference();
            if (ref != null && ref.isValid()) {
                Store<EntityStore> store = ref.getStore();
                World world = ((EntityStore)store.getExternalData()).getWorld();
                return CompletableFuture.runAsync(() -> {
                    PlayerRef playerRefComponent = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());

                    assert playerRefComponent != null;

                    UniqueItemUsagesComponent uniqueItemUsagesComponent =  store.getComponent(ref, UniqueItemUsagesComponent.getComponentType());
                    assert uniqueItemUsagesComponent != null;

                    if (uniqueItemUsagesComponent.hasUsedUniqueItem("Upgrade_Backpack_Light")) {
                        player.getPageManager().openCustomPage(ref, store, new SettingPage(playerRefComponent, CustomPageLifetime.CanDismiss));
                    } else {
                        PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                        assert playerRef != null;
                        NotificationUtil.sendNotification(
                                playerRef.getPacketHandler(), Message.translation("server.commands.backpacklight.dontHaveUpgrade")
                        );
                    }

                }, world);
            } else {
                context.sendMessage(InventorySeeCommand.MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
                return CompletableFuture.completedFuture((Void) null);
            }
        } else {
            return CompletableFuture.completedFuture((Void) null);
        }
    }
}
