/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.flag;

import io.papermc.paper.util.Holderable;
import io.papermc.paper.world.flag.FeatureDependant;
import io.papermc.paper.world.flag.PaperFeatureFlagProviderImpl;
import java.util.Set;
import net.minecraft.world.flag.FeatureElement;
import org.bukkit.FeatureFlag;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PaperFeatureDependent<M extends FeatureElement>
extends FeatureDependant,
Holderable<M> {
    @Override
    default public @Unmodifiable Set<FeatureFlag> requiredFeatures() {
        return PaperFeatureFlagProviderImpl.fromNms(((FeatureElement)this.getHandle()).requiredFeatures());
    }
}

