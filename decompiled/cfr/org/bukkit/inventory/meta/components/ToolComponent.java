/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import java.util.Collection;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public interface ToolComponent
extends ConfigurationSerializable {
    public float getDefaultMiningSpeed();

    public void setDefaultMiningSpeed(float var1);

    public int getDamagePerBlock();

    public void setDamagePerBlock(int var1);

    @NotNull
    public List<ToolRule> getRules();

    public void setRules(@NotNull List<ToolRule> var1);

    @NotNull
    public ToolRule addRule(@NotNull Material var1, @Nullable Float var2, @Nullable Boolean var3);

    @NotNull
    public ToolRule addRule(@NotNull Collection<Material> var1, @Nullable Float var2, @Nullable Boolean var3);

    @NotNull
    public ToolRule addRule(@NotNull Tag<Material> var1, @Nullable Float var2, @Nullable Boolean var3);

    public boolean removeRule(@NotNull ToolRule var1);

    public static interface ToolRule
    extends ConfigurationSerializable {
        @NotNull
        public Collection<Material> getBlocks();

        public void setBlocks(@NotNull Material var1);

        public void setBlocks(@NotNull Collection<Material> var1);

        public void setBlocks(@NotNull Tag<Material> var1);

        @Nullable
        public Float getSpeed();

        public void setSpeed(@Nullable Float var1);

        @Nullable
        public Boolean isCorrectForDrops();

        public void setCorrectForDrops(@Nullable Boolean var1);
    }
}

