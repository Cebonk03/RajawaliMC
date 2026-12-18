// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.projectiles;

import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import org.bukkit.util.Vector;
import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.NotNull;

public interface ProjectileSource
{
    @NotNull
    default <T extends Projectile> T launchProjectile(@NotNull final Class<? extends T> projectile) {
        return this.launchProjectile(projectile, (Vector)null);
    }
    
    @NotNull
    default <T extends Projectile> T launchProjectile(@NotNull final Class<? extends T> projectile, @Nullable final Vector velocity) {
        return this.launchProjectile(projectile, velocity, (Consumer<? super T>)null);
    }
    
    @NotNull
     <T extends Projectile> T launchProjectile(@NotNull final Class<? extends T> p0, @Nullable final Vector p1, final Consumer<? super T> p2);
}
