// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import net.kyori.adventure.translation.Translatable;
import com.google.common.collect.Lists;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import java.util.Locale;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;
import java.util.Map;
import com.destroystokyo.paper.entity.villager.Reputation;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public interface Villager extends AbstractVillager
{
    @NotNull
    Profession getProfession();
    
    void setProfession(@NotNull final Profession p0);
    
    @NotNull
    Type getVillagerType();
    
    void setVillagerType(@NotNull final Type p0);
    
    int getVillagerLevel();
    
    void setVillagerLevel(final int p0);
    
    int getVillagerExperience();
    
    void setVillagerExperience(final int p0);
    
    boolean increaseLevel(final int p0);
    
    boolean addTrades(final int p0);
    
    int getRestocksToday();
    
    void setRestocksToday(final int p0);
    
    boolean sleep(@NotNull final Location p0);
    
    void wakeup();
    
    void shakeHead();
    
    @Nullable
    ZombieVillager zombify();
    
    @NotNull
    Reputation getReputation(@NotNull final UUID p0);
    
    @NotNull
    Map<UUID, Reputation> getReputations();
    
    void setReputation(@NotNull final UUID p0, @NotNull final Reputation p1);
    
    void setReputations(@NotNull final Map<UUID, Reputation> p0);
    
    void clearReputations();
    
    void updateDemand();
    
    void restock();
    
    public interface Type extends OldEnum<Type>, Keyed
    {
        public static final Type DESERT = getType("desert");
        public static final Type JUNGLE = getType("jungle");
        public static final Type PLAINS = getType("plains");
        public static final Type SAVANNA = getType("savanna");
        public static final Type SNOW = getType("snow");
        public static final Type SWAMP = getType("swamp");
        public static final Type TAIGA = getType("taiga");
        
        @NotNull
        default Type getType(@NotNull final String key) {
            return Registry.VILLAGER_TYPE.getOrThrow(NamespacedKey.minecraft(key));
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type valueOf(@NotNull final String name) {
            final Type type = Registry.VILLAGER_TYPE.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(type != null, "No villager type found with the name %s", name);
            return type;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type[] values() {
            return Lists.newArrayList((Iterable<?>)Registry.VILLAGER_TYPE).toArray(new Type[0]);
        }
    }
    
    public interface Profession extends OldEnum<Profession>, Keyed, Translatable
    {
        public static final Profession ARMORER = getProfession("armorer");
        public static final Profession BUTCHER = getProfession("butcher");
        public static final Profession CARTOGRAPHER = getProfession("cartographer");
        public static final Profession CLERIC = getProfession("cleric");
        public static final Profession FARMER = getProfession("farmer");
        public static final Profession FISHERMAN = getProfession("fisherman");
        public static final Profession FLETCHER = getProfession("fletcher");
        public static final Profession LEATHERWORKER = getProfession("leatherworker");
        public static final Profession LIBRARIAN = getProfession("librarian");
        public static final Profession MASON = getProfession("mason");
        public static final Profession NITWIT = getProfession("nitwit");
        public static final Profession NONE = getProfession("none");
        public static final Profession SHEPHERD = getProfession("shepherd");
        public static final Profession TOOLSMITH = getProfession("toolsmith");
        public static final Profession WEAPONSMITH = getProfession("weaponsmith");
        
        @NotNull
        default Profession getProfession(@NotNull final String key) {
            return Registry.VILLAGER_PROFESSION.getOrThrow(NamespacedKey.minecraft(key));
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Profession valueOf(@NotNull final String name) {
            final Profession profession = Registry.VILLAGER_PROFESSION.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(profession != null, "No villager profession found with the name %s", name);
            return profession;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Profession[] values() {
            return Lists.newArrayList((Iterable<?>)Registry.VILLAGER_PROFESSION).toArray(new Profession[0]);
        }
        
        @NotNull
        default String translationKey() {
            return "entity.minecraft.villager." + this.getKey().getKey();
        }
    }
}
