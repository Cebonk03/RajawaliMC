// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.GameEvent;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class GameEventTagKeys
{
    public static final TagKey<GameEvent> ALLAY_CAN_LISTEN;
    public static final TagKey<GameEvent> IGNORE_VIBRATIONS_SNEAKING;
    public static final TagKey<GameEvent> SHRIEKER_CAN_LISTEN;
    public static final TagKey<GameEvent> VIBRATIONS;
    public static final TagKey<GameEvent> WARDEN_CAN_LISTEN;
    
    private GameEventTagKeys() {
    }
    
    public static TagKey<GameEvent> create(final Key key) {
        return TagKey.create(RegistryKey.GAME_EVENT, key);
    }
    
    static {
        ALLAY_CAN_LISTEN = create(Key.key("allay_can_listen"));
        IGNORE_VIBRATIONS_SNEAKING = create(Key.key("ignore_vibrations_sneaking"));
        SHRIEKER_CAN_LISTEN = create(Key.key("shrieker_can_listen"));
        VIBRATIONS = create(Key.key("vibrations"));
        WARDEN_CAN_LISTEN = create(Key.key("warden_can_listen"));
    }
}
