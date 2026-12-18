// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.flag;

import org.bukkit.FeatureFlag;
import java.util.Set;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.util.Holderable;
import net.minecraft.world.flag.FeatureElement;

@NullMarked
public interface PaperFeatureDependent<M extends FeatureElement> extends FeatureDependant, Holderable<M>
{
    default Set<FeatureFlag> requiredFeatures() {
        return PaperFeatureFlagProviderImpl.fromNms(this.getHandle().requiredFeatures());
    }
}
