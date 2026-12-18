/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import org.bukkit.entity.Fish;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface SchoolableFish
extends Fish {
    public void startFollowing(SchoolableFish var1);

    public void stopFollowing();

    public int getSchoolSize();

    public int getMaxSchoolSize();

    public @Nullable SchoolableFish getSchoolLeader();
}

