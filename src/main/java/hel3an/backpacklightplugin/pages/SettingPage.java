package hel3an.backpacklightplugin.pages;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.modules.entity.component.DynamicLight;
import com.hypixel.hytale.server.core.ui.DropdownEntryInfo;
import com.hypixel.hytale.server.core.ui.LocalizableString;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.codec.builder.BuilderCodec.Builder;
import hel3an.backpacklightplugin.components.BackpackLightData;
import hel3an.backpacklightplugin.system.BackpackLightSystem;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.logging.Level;

import static com.hypixel.hytale.logger.HytaleLogger.getLogger;
import static hel3an.backpacklightplugin.BackpackLightPlugin.BACKPACK_LIGHT_DATA;

public class SettingPage extends InteractiveCustomUIPage<SettingPage.BackpackLightSettingsData> {

    public SettingPage(@Nonnull PlayerRef playerRef, @Nonnull CustomPageLifetime lifetime) {
        super(playerRef, lifetime, BackpackLightSettingsData.CODEC);

    }

    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder uiCommandBuilder, @Nonnull UIEventBuilder uiEventBuilder, @Nonnull Store<EntityStore> store) {
        uiCommandBuilder.append("Pages/BackpackLightSettingGui.ui");
        List<DropdownEntryInfo> entryInfoList = List.of(
                new DropdownEntryInfo(LocalizableString.fromMessageId("server.ui.custom.backpacklight.settings.dim"), "dim"),
                new DropdownEntryInfo(LocalizableString.fromMessageId("server.ui.custom.backpacklight.settings.normal"), "normal"),
                new DropdownEntryInfo(LocalizableString.fromMessageId("server.ui.custom.backpacklight.settings.bright"), "bright")
        );

        BackpackLightData saved = store.ensureAndGetComponent(ref, BACKPACK_LIGHT_DATA);
        String modeId = saved.getMode();
        BackpackLightSystem.LightMode mode = BackpackLightSystem.LightMode.fromId(modeId);

        if (mode.id == BackpackLightSystem.LightMode.NONE.id) {
            uiCommandBuilder.set("#LightSettingButton.Text", "Enable");
        } else {
            uiCommandBuilder.set("#LightSettingButton.Text", "Disable");
        }

        uiCommandBuilder.set("#LightModeDropdown.Entries", entryInfoList);

        if (mode.id == BackpackLightSystem.LightMode.NONE.id) {
            uiCommandBuilder.set("#LightModeRow.Visible", false);
        } else {
            uiCommandBuilder.set("#LightModeDropdown.Value", mode.id);
        }

        uiEventBuilder.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#LightSettingButton",
                EventData.of("Button", "LightSettingButton"),
                false);

        uiEventBuilder.addEventBinding(
                CustomUIEventBindingType.ValueChanged,
                "#LightModeDropdown",
                new EventData()
                        .append("DropdownBox", "LightModeDropdown")
                        .append("@Value", "#LightModeDropdown.Value"),
                false
        );
    }

    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull BackpackLightSettingsData data) {
        super.handleDataEvent(ref, store, data);

        Player player = ref.getStore().getComponent(ref, Player.getComponentType());
        assert player != null;

        BackpackLightData saved = store.ensureAndGetComponent(ref, BACKPACK_LIGHT_DATA);
        String modeId = saved.getMode();
        BackpackLightSystem.LightMode mode = BackpackLightSystem.LightMode.fromId(modeId);

        UIEventBuilder eventBuilder = new UIEventBuilder();
        UICommandBuilder commandBuilder = new UICommandBuilder();

        if (data.button != null && data.button.equals("LightSettingButton")) {
            if (mode.id == BackpackLightSystem.LightMode.NONE.id) {
                BackpackLightSystem.changePlayerLight(player, BackpackLightSystem.LightMode.NORMAL);
                commandBuilder.set("#LightSettingButton.Text", "Disable");
                commandBuilder.set("#LightModeRow.Visible", true);
                commandBuilder.set("#LightModeDropdown.Value", BackpackLightSystem.LightMode.NORMAL.id);
            } else {
                BackpackLightSystem.changePlayerLight(player, BackpackLightSystem.LightMode.NONE);
                commandBuilder.set("#LightSettingButton.Text", "Enable");
                commandBuilder.set("#LightModeRow.Visible", false);
            }
        }

        if (data.dropDownBox != null && data.dropDownBox.equals("LightModeDropdown")) {
            BackpackLightSystem.changePlayerLight(player, BackpackLightSystem.LightMode.fromId(data.value));
        }

        this.sendUpdate(commandBuilder, eventBuilder, false);
    }

    public static class BackpackLightSettingsData {
        static final String KEY_BUTTON = "Button";
        static final String KEY_SWITCH_LIGHT_BUTTON_ACTION = "SwitchLightButtonAction";
        static final String DROPDOWN_BOX = "DropdownBox";
        static final String DROPDOWN_BOX_CHANGE_LIGHTMODE_ACTION = "SwitchLightModeDropdownBoxAction";
        static final String KEY_VALUE = "@Value";
        public static final BuilderCodec<BackpackLightSettingsData> CODEC;
        private String button;
        private String switchLightButtonAction;
        private String dropDownBox;
        private String changeLightModeDropDownBoxAction;
        private String value;


        static {
            CODEC = BuilderCodec.builder(BackpackLightSettingsData.class, BackpackLightSettingsData::new)
                    .addField(
                            new KeyedCodec<>(KEY_BUTTON, Codec.STRING),
                            (d, s) -> d.button = s,
                            d -> d.button
                    )
                    .addField(
                            new KeyedCodec<>(KEY_SWITCH_LIGHT_BUTTON_ACTION, Codec.STRING),
                            (d, s) -> d.switchLightButtonAction = s,
                            d -> d.switchLightButtonAction
                    ).addField(
                            new KeyedCodec<>(DROPDOWN_BOX, Codec.STRING),
                            (d, s) -> d.dropDownBox = s,
                            d -> d.dropDownBox
                    ).addField(
                            new KeyedCodec<>(DROPDOWN_BOX_CHANGE_LIGHTMODE_ACTION, Codec.STRING),
                            (d, s) -> d.changeLightModeDropDownBoxAction = s,
                            d -> d.changeLightModeDropDownBoxAction
                    ).addField(
                            new KeyedCodec<>(KEY_VALUE, Codec.STRING),
                            (d, v) -> d.value = v,
                            d -> d.value
                    )
                    .build();

        }
    }
}
