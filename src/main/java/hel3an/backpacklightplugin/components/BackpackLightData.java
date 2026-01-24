package hel3an.backpacklightplugin.components;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public final class BackpackLightData implements Component<EntityStore> {
    public static final BuilderCodec<BackpackLightData> CODEC =
            BuilderCodec.builder(BackpackLightData.class, BackpackLightData::new)
                    .addField(new KeyedCodec<>("Mode", Codec.STRING),
                            (d, v) -> d.mode = v,
                            d -> d.mode
                    )
                    .build();

    private String mode = "normal"; // дефолт

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    @Override
    public Component<EntityStore> clone() {
        BackpackLightData copy = new BackpackLightData();
        copy.mode = this.mode;
        return copy;
    }
}
