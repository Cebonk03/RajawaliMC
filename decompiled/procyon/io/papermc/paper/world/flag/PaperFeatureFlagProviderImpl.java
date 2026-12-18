// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.flag;

import com.google.common.collect.ImmutableBiMap;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.GameRule;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import org.bukkit.potion.PotionType;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.entity.EntityType;
import net.minecraft.world.flag.FeatureElement;
import java.util.Iterator;
import java.util.Collections;
import net.minecraft.world.flag.FeatureFlags;
import java.util.HashSet;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.Set;
import org.bukkit.FeatureFlag;
import com.google.common.collect.BiMap;

public class PaperFeatureFlagProviderImpl implements FeatureFlagProvider
{
    public static final BiMap<FeatureFlag, net.minecraft.world.flag.FeatureFlag> FLAGS;
    
    @Override
    public Set<FeatureFlag> requiredFeatures(final FeatureDependant dependant) {
        final FeatureFlagSet requiredFeatures = getFeatureElement(dependant).requiredFeatures();
        return fromNms(requiredFeatures);
    }
    
    public static Set<FeatureFlag> fromNms(final FeatureFlagSet flagSet) {
        final Set<FeatureFlag> flags = new HashSet<FeatureFlag>();
        for (final net.minecraft.world.flag.FeatureFlag nmsFlag : FeatureFlags.REGISTRY.names.values()) {
            if (flagSet.contains(nmsFlag)) {
                flags.add(PaperFeatureFlagProviderImpl.FLAGS.inverse().get(nmsFlag));
            }
        }
        return Collections.unmodifiableSet((Set<? extends FeatureFlag>)flags);
    }
    
    static FeatureElement getFeatureElement(final FeatureDependant dependant) {
        if (dependant instanceof final EntityType entityType) {
            return CraftEntityType.bukkitToMinecraft(entityType);
        }
        if (dependant instanceof final PotionType potionType) {
            return CraftPotionType.bukkitToMinecraft(potionType);
        }
        if (dependant instanceof GameRule) {
            final GameRule<?> gameRule = (GameRule<?>)dependant;
            return () -> CraftGameRule.bukkitToMinecraft((GameRule<Object>)gameRule).requiredFeatures();
        }
        throw new IllegalArgumentException(String.valueOf(dependant) + " is not a valid feature dependant");
    }
    
    static {
        FLAGS = ImmutableBiMap.of(FeatureFlag.MINECART_IMPROVEMENTS, FeatureFlags.MINECART_IMPROVEMENTS, FeatureFlag.REDSTONE_EXPERIMENTS, FeatureFlags.REDSTONE_EXPERIMENTS, FeatureFlag.TRADE_REBALANCE, FeatureFlags.TRADE_REBALANCE, FeatureFlag.VANILLA, FeatureFlags.VANILLA);
    }
}
