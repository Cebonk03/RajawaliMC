/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.Datapack;
import io.papermc.paper.datapack.DatapackSource;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.FeatureFlag;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface DiscoveredDatapack {
    @Contract(pure=true)
    public String getName();

    public Component getTitle();

    public Component getDescription();

    public boolean isRequired();

    public Datapack.Compatibility getCompatibility();

    public @Unmodifiable Set<FeatureFlag> getRequiredFeatures();

    public DatapackSource getSource();
}

