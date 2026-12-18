// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.BossBarImplementationImpl;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBarImplementation;

public class BossBarImplementationProvider implements BossBarImplementation.Provider
{
    @NotNull
    @Override
    public BossBarImplementation create(@NotNull final BossBar bar) {
        return new BossBarImplementationImpl(bar);
    }
}
