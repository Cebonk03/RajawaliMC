/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.BossBarImplementationImpl;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBarImplementation;
import org.jetbrains.annotations.NotNull;

public class BossBarImplementationProvider
implements BossBarImplementation.Provider {
    private static transient /* synthetic */ String TjIOKbPJkp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public BossBarImplementation create(@NotNull BossBar bar) {
        return new BossBarImplementationImpl(bar);
    }
}

