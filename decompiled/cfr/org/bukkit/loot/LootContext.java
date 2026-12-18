/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.loot;

import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LootContext {
    public static final int DEFAULT_LOOT_MODIFIER = -1;
    private final Location location;
    private final float luck;
    private final int lootingModifier;
    private final Entity lootedEntity;
    private final HumanEntity killer;
    private static transient /* synthetic */ String sprBEwHuPH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootContext(@NotNull Location location, float luck, int lootingModifier, @Nullable Entity lootedEntity, @Nullable HumanEntity killer) {
        Preconditions.checkArgument(location != null, "LootContext location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, "LootContext World cannot be null");
        this.location = location.clone();
        this.luck = luck;
        this.lootingModifier = lootingModifier;
        this.lootedEntity = lootedEntity;
        this.killer = killer;
    }

    @NotNull
    public Location getLocation() {
        return this.location.clone();
    }

    public float getLuck() {
        return this.luck;
    }

    @Deprecated(since="1.21", forRemoval=true)
    public int getLootingModifier() {
        return this.lootingModifier;
    }

    @Nullable
    public Entity getLootedEntity() {
        return this.lootedEntity;
    }

    @Nullable
    public HumanEntity getKiller() {
        return this.killer;
    }

    public static class Builder {
        private final Location location;
        private float luck;
        private int lootingModifier = -1;
        private Entity lootedEntity;
        private HumanEntity killer;
        private static transient /* synthetic */ String cloyLmUwsO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Builder(@NotNull Location location) {
            this.location = location.clone();
        }

        @NotNull
        public Builder luck(float luck) {
            this.luck = luck;
            return this;
        }

        @Deprecated(since="1.21", forRemoval=true)
        @NotNull
        public Builder lootingModifier(int modifier) {
            this.lootingModifier = modifier;
            return this;
        }

        @NotNull
        public Builder lootedEntity(@Nullable Entity lootedEntity) {
            this.lootedEntity = lootedEntity;
            return this;
        }

        @NotNull
        public Builder killer(@Nullable HumanEntity killer) {
            this.killer = killer;
            return this;
        }

        @NotNull
        public LootContext build() {
            return new LootContext(this.location, this.luck, this.lootingModifier, this.lootedEntity, this.killer);
        }
    }
}

