/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Villager;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class VillagerTypeKeys {
    public static final TypedKey<Villager.Type> DESERT = VillagerTypeKeys.create(Key.key("desert"));
    public static final TypedKey<Villager.Type> JUNGLE = VillagerTypeKeys.create(Key.key("jungle"));
    public static final TypedKey<Villager.Type> PLAINS = VillagerTypeKeys.create(Key.key("plains"));
    public static final TypedKey<Villager.Type> SAVANNA = VillagerTypeKeys.create(Key.key("savanna"));
    public static final TypedKey<Villager.Type> SNOW = VillagerTypeKeys.create(Key.key("snow"));
    public static final TypedKey<Villager.Type> SWAMP = VillagerTypeKeys.create(Key.key("swamp"));
    public static final TypedKey<Villager.Type> TAIGA = VillagerTypeKeys.create(Key.key("taiga"));
    private static transient /* synthetic */ String FZoFVSdvAj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VillagerTypeKeys() {
    }

    private static TypedKey<Villager.Type> create(Key key) {
        return TypedKey.create(RegistryKey.VILLAGER_TYPE, key);
    }
}

