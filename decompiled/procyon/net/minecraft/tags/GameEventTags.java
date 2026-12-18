// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gameevent.GameEvent;

public class GameEventTags
{
    public static final TagKey<GameEvent> VIBRATIONS;
    public static final TagKey<GameEvent> WARDEN_CAN_LISTEN;
    public static final TagKey<GameEvent> SHRIEKER_CAN_LISTEN;
    public static final TagKey<GameEvent> IGNORE_VIBRATIONS_SNEAKING;
    public static final TagKey<GameEvent> ALLAY_CAN_LISTEN;
    
    private static TagKey<GameEvent> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<GameEvent>>)Registries.GAME_EVENT, Identifier.withDefaultNamespace(name));
    }
    
    static {
        VIBRATIONS = create("vibrations");
        WARDEN_CAN_LISTEN = create("warden_can_listen");
        SHRIEKER_CAN_LISTEN = create("shrieker_can_listen");
        IGNORE_VIBRATIONS_SNEAKING = create("ignore_vibrations_sneaking");
        ALLAY_CAN_LISTEN = create("allay_can_listen");
    }
}
