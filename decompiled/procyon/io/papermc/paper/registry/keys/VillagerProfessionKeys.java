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
public final class VillagerProfessionKeys
{
    public static final TypedKey<Villager.Profession> ARMORER;
    public static final TypedKey<Villager.Profession> BUTCHER;
    public static final TypedKey<Villager.Profession> CARTOGRAPHER;
    public static final TypedKey<Villager.Profession> CLERIC;
    public static final TypedKey<Villager.Profession> FARMER;
    public static final TypedKey<Villager.Profession> FISHERMAN;
    public static final TypedKey<Villager.Profession> FLETCHER;
    public static final TypedKey<Villager.Profession> LEATHERWORKER;
    public static final TypedKey<Villager.Profession> LIBRARIAN;
    public static final TypedKey<Villager.Profession> MASON;
    public static final TypedKey<Villager.Profession> NITWIT;
    public static final TypedKey<Villager.Profession> NONE;
    public static final TypedKey<Villager.Profession> SHEPHERD;
    public static final TypedKey<Villager.Profession> TOOLSMITH;
    public static final TypedKey<Villager.Profession> WEAPONSMITH;
    
    private VillagerProfessionKeys() {
    }
    
    private static TypedKey<Villager.Profession> create(final Key key) {
        return TypedKey.create(RegistryKey.VILLAGER_PROFESSION, key);
    }
    
    static {
        ARMORER = create(Key.key("armorer"));
        BUTCHER = create(Key.key("butcher"));
        CARTOGRAPHER = create(Key.key("cartographer"));
        CLERIC = create(Key.key("cleric"));
        FARMER = create(Key.key("farmer"));
        FISHERMAN = create(Key.key("fisherman"));
        FLETCHER = create(Key.key("fletcher"));
        LEATHERWORKER = create(Key.key("leatherworker"));
        LIBRARIAN = create(Key.key("librarian"));
        MASON = create(Key.key("mason"));
        NITWIT = create(Key.key("nitwit"));
        NONE = create(Key.key("none"));
        SHEPHERD = create(Key.key("shepherd"));
        TOOLSMITH = create(Key.key("toolsmith"));
        WEAPONSMITH = create(Key.key("weaponsmith"));
    }
}
