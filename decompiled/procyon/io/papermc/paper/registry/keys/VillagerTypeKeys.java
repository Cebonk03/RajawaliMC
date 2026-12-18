// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Villager;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class VillagerTypeKeys
{
    public static final TypedKey<Villager.Type> DESERT;
    public static final TypedKey<Villager.Type> JUNGLE;
    public static final TypedKey<Villager.Type> PLAINS;
    public static final TypedKey<Villager.Type> SAVANNA;
    public static final TypedKey<Villager.Type> SNOW;
    public static final TypedKey<Villager.Type> SWAMP;
    public static final TypedKey<Villager.Type> TAIGA;
    
    private VillagerTypeKeys() {
    }
    
    private static TypedKey<Villager.Type> create(final Key key) {
        return TypedKey.create(RegistryKey.VILLAGER_TYPE, key);
    }
    
    static {
        DESERT = create(Key.key("desert"));
        JUNGLE = create(Key.key("jungle"));
        PLAINS = create(Key.key("plains"));
        SAVANNA = create(Key.key("savanna"));
        SNOW = create(Key.key("snow"));
        SWAMP = create(Key.key("swamp"));
        TAIGA = create(Key.key("taiga"));
    }
}
