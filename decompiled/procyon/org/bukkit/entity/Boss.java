// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.boss.BossBar;

public interface Boss extends Entity
{
    @Nullable
    BossBar getBossBar();
}
