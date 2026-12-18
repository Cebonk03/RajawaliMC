// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import net.minecraft.world.item.component.ResolvableProfile;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface SharedPlayerProfile
{
    @Nullable
    UUID getUniqueId();
    
    @Nullable
    String getName();
    
    boolean removeProperty(@NotNull final String p0);
    
    @Nullable
    Property getProperty(@NotNull final String p0);
    
    @Nullable
    void setProperty(@NotNull final String p0, @Nullable final Property p1);
    
    @NotNull
    GameProfile buildGameProfile();
    
    @NotNull
    ResolvableProfile buildResolvableProfile();
}
