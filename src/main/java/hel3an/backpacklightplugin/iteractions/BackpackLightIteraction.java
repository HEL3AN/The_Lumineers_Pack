package hel3an.backpacklightplugin.iteractions;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.WaitForDataFrom;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.data.UniqueItemUsagesComponent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import hel3an.backpacklightplugin.system.BackpackLightSystem;

import javax.annotation.Nonnull;

public class BackpackLightIteraction extends SimpleInstantInteraction {
    public static final BuilderCodec<BackpackLightIteraction> CODEC = BuilderCodec.builder(
                    BackpackLightIteraction.class, BackpackLightIteraction::new, SimpleInstantInteraction.CODEC
            )
            .build();

    @Nonnull
    @Override
    public WaitForDataFrom getWaitForDataFrom() {
        return WaitForDataFrom.Server;
    }

    @Override
    protected void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();
        assert commandBuffer != null;

        Ref<EntityStore> ref = context.getEntity();

        Player player = commandBuffer.getComponent(ref, Player.getComponentType());
        assert player != null;

        PlayerRef playerRef = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        assert playerRef != null;

        Store<EntityStore> playerStore = playerRef.getReference().getStore();

        World world = player.getWorld();

        UniqueItemUsagesComponent uniqueItemUsagesComponent = playerStore.getComponent(player.getReference(), UniqueItemUsagesComponent.getComponentType());
        assert uniqueItemUsagesComponent != null;

        if (uniqueItemUsagesComponent.hasUsedUniqueItem("Upgrade_Backpack_Light")) {
            NotificationUtil.sendNotification(
                    playerRef.getPacketHandler(), Message.translation("server.iteractions.backpackLightIteraction.alreadyHaveBackpackLight")
            );
            context.getState().state = InteractionState.Failed;
            return;
        }

        if (player.getInventory().getBackpack().getCapacity() > 0) {
            world.execute(() -> {
                BackpackLightSystem.applyPlayerLight(player);
            });
            uniqueItemUsagesComponent.recordUniqueItemUsage("Upgrade_Backpack_Light");

            context.getHeldItemContainer().removeItemStackFromSlot(context.getHeldItemSlot(), context.getHeldItem(), 1);

            NotificationUtil.sendNotification(
                    playerRef.getPacketHandler(), Message.translation("server.iteractions.backpackLightIteraction.compeleted")
            );
            context.getState().state = InteractionState.Finished;
        } else {
            NotificationUtil.sendNotification(
                    playerRef.getPacketHandler(), Message.translation("server.iteractions.backpackLightIteraction.dontHaveBackpack")
            );
            context.getState().state = InteractionState.Failed;
        }
    }
}
