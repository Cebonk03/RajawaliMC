/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Sheep;
import org.bukkit.entity.Spellcaster;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Evoker
extends Spellcaster {
    @Deprecated(since="1.11.2")
    @NotNull
    public Spell getCurrentSpell();

    @Deprecated(since="1.11.2")
    public void setCurrentSpell(@Nullable Spell var1);

    @Nullable
    public Sheep getWololoTarget();

    public void setWololoTarget(@Nullable Sheep var1);

    @Deprecated(since="1.11.2")
    public static enum Spell {
        NONE,
        SUMMON,
        FANGS,
        WOLOLO,
        DISAPPEAR,
        BLINDNESS;

    }
}

