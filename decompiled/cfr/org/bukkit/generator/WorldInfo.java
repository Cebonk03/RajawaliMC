/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.generator;

import io.papermc.paper.world.flag.FeatureFlagSetHolder;
import java.util.UUID;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.jetbrains.annotations.NotNull;

public interface WorldInfo
extends FeatureFlagSetHolder {
    @NotNull
    public String getName();

    @NotNull
    public UUID getUID();

    @NotNull
    public World.Environment getEnvironment();

    public long getSeed();

    public int getMinHeight();

    public int getMaxHeight();

    @NotNull
    public BiomeProvider vanillaBiomeProvider();
}

