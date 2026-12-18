/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.villager.Reputation;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.translation.Translatable;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.util.OldEnum;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Villager
extends AbstractVillager {
    @NotNull
    public Profession getProfession();

    public void setProfession(@NotNull Profession var1);

    @NotNull
    public Type getVillagerType();

    public void setVillagerType(@NotNull Type var1);

    public int getVillagerLevel();

    public void setVillagerLevel(int var1);

    public int getVillagerExperience();

    public void setVillagerExperience(int var1);

    public boolean increaseLevel(int var1);

    public boolean addTrades(int var1);

    public int getRestocksToday();

    public void setRestocksToday(int var1);

    public boolean sleep(@NotNull Location var1);

    public void wakeup();

    public void shakeHead();

    @Nullable
    public ZombieVillager zombify();

    @NotNull
    public Reputation getReputation(@NotNull UUID var1);

    @NotNull
    public Map<UUID, Reputation> getReputations();

    public void setReputation(@NotNull UUID var1, @NotNull Reputation var2);

    public void setReputations(@NotNull Map<UUID, Reputation> var1);

    public void clearReputations();

    public void updateDemand();

    public void restock();

    public static interface Profession
    extends OldEnum<Profession>,
    Keyed,
    Translatable {
        public static final Profession ARMORER = Profession.getProfession("armorer");
        public static final Profession BUTCHER = Profession.getProfession("butcher");
        public static final Profession CARTOGRAPHER = Profession.getProfession("cartographer");
        public static final Profession CLERIC = Profession.getProfession("cleric");
        public static final Profession FARMER = Profession.getProfession("farmer");
        public static final Profession FISHERMAN = Profession.getProfession("fisherman");
        public static final Profession FLETCHER = Profession.getProfession("fletcher");
        public static final Profession LEATHERWORKER = Profession.getProfession("leatherworker");
        public static final Profession LIBRARIAN = Profession.getProfession("librarian");
        public static final Profession MASON = Profession.getProfession("mason");
        public static final Profession NITWIT = Profession.getProfession("nitwit");
        public static final Profession NONE = Profession.getProfession("none");
        public static final Profession SHEPHERD = Profession.getProfession("shepherd");
        public static final Profession TOOLSMITH = Profession.getProfession("toolsmith");
        public static final Profession WEAPONSMITH = Profession.getProfession("weaponsmith");

        @NotNull
        private static Profession getProfession(@NotNull String key) {
            return Registry.VILLAGER_PROFESSION.getOrThrow(NamespacedKey.minecraft(key));
        }

        @Deprecated(since="1.21", forRemoval=true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion="1.22")
        public static Profession valueOf(@NotNull String name) {
            Profession profession = Registry.VILLAGER_PROFESSION.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(profession != null, "No villager profession found with the name %s", (Object)name);
            return profession;
        }

        @Deprecated(since="1.21", forRemoval=true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion="1.22")
        public static Profession[] values() {
            return Lists.newArrayList(Registry.VILLAGER_PROFESSION).toArray(new Profession[0]);
        }

        @Override
        @NotNull
        default public String translationKey() {
            return "entity.minecraft.villager." + this.getKey().getKey();
        }
    }

    public static interface Type
    extends OldEnum<Type>,
    Keyed {
        public static final Type DESERT = Type.getType("desert");
        public static final Type JUNGLE = Type.getType("jungle");
        public static final Type PLAINS = Type.getType("plains");
        public static final Type SAVANNA = Type.getType("savanna");
        public static final Type SNOW = Type.getType("snow");
        public static final Type SWAMP = Type.getType("swamp");
        public static final Type TAIGA = Type.getType("taiga");

        @NotNull
        private static Type getType(@NotNull String key) {
            return Registry.VILLAGER_TYPE.getOrThrow(NamespacedKey.minecraft(key));
        }

        @Deprecated(since="1.21", forRemoval=true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion="1.22")
        public static Type valueOf(@NotNull String name) {
            Type type = Registry.VILLAGER_TYPE.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(type != null, "No villager type found with the name %s", (Object)name);
            return type;
        }

        @Deprecated(since="1.21", forRemoval=true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion="1.22")
        public static Type[] values() {
            return Lists.newArrayList(Registry.VILLAGER_TYPE).toArray(new Type[0]);
        }
    }
}

