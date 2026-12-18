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
public final class VillagerProfessionKeys {
    public static final TypedKey<Villager.Profession> ARMORER = VillagerProfessionKeys.create(Key.key("armorer"));
    public static final TypedKey<Villager.Profession> BUTCHER = VillagerProfessionKeys.create(Key.key("butcher"));
    public static final TypedKey<Villager.Profession> CARTOGRAPHER = VillagerProfessionKeys.create(Key.key("cartographer"));
    public static final TypedKey<Villager.Profession> CLERIC = VillagerProfessionKeys.create(Key.key("cleric"));
    public static final TypedKey<Villager.Profession> FARMER = VillagerProfessionKeys.create(Key.key("farmer"));
    public static final TypedKey<Villager.Profession> FISHERMAN = VillagerProfessionKeys.create(Key.key("fisherman"));
    public static final TypedKey<Villager.Profession> FLETCHER = VillagerProfessionKeys.create(Key.key("fletcher"));
    public static final TypedKey<Villager.Profession> LEATHERWORKER = VillagerProfessionKeys.create(Key.key("leatherworker"));
    public static final TypedKey<Villager.Profession> LIBRARIAN = VillagerProfessionKeys.create(Key.key("librarian"));
    public static final TypedKey<Villager.Profession> MASON = VillagerProfessionKeys.create(Key.key("mason"));
    public static final TypedKey<Villager.Profession> NITWIT = VillagerProfessionKeys.create(Key.key("nitwit"));
    public static final TypedKey<Villager.Profession> NONE = VillagerProfessionKeys.create(Key.key("none"));
    public static final TypedKey<Villager.Profession> SHEPHERD = VillagerProfessionKeys.create(Key.key("shepherd"));
    public static final TypedKey<Villager.Profession> TOOLSMITH = VillagerProfessionKeys.create(Key.key("toolsmith"));
    public static final TypedKey<Villager.Profession> WEAPONSMITH = VillagerProfessionKeys.create(Key.key("weaponsmith"));
    private static transient /* synthetic */ String rjJcFgaTBE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VillagerProfessionKeys() {
    }

    private static TypedKey<Villager.Profession> create(Key key) {
        return TypedKey.create(RegistryKey.VILLAGER_PROFESSION, key);
    }
}

