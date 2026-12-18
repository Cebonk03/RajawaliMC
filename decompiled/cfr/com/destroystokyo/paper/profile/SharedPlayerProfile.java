/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.profile;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SharedPlayerProfile {
    @Nullable
    public UUID getUniqueId();

    @Nullable
    public String getName();

    public boolean removeProperty(@NotNull String var1);

    @Nullable
    public Property getProperty(@NotNull String var1);

    @Nullable
    public void setProperty(@NotNull String var1, @Nullable Property var2);

    @NotNull
    public GameProfile buildGameProfile();

    @NotNull
    public ResolvableProfile buildResolvableProfile();
}

