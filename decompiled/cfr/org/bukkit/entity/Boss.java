/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface Boss
extends Entity {
    @Nullable
    public BossBar getBossBar();
}

