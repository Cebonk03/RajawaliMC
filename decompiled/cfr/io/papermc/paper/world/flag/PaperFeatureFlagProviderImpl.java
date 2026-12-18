/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.flag;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import io.papermc.paper.world.flag.FeatureDependant;
import io.papermc.paper.world.flag.FeatureFlagProvider;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import org.bukkit.GameRule;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionType;

public class PaperFeatureFlagProviderImpl
implements FeatureFlagProvider {
    public static final BiMap<org.bukkit.FeatureFlag, FeatureFlag> FLAGS = ImmutableBiMap.of(org.bukkit.FeatureFlag.MINECART_IMPROVEMENTS, FeatureFlags.MINECART_IMPROVEMENTS, org.bukkit.FeatureFlag.REDSTONE_EXPERIMENTS, FeatureFlags.REDSTONE_EXPERIMENTS, org.bukkit.FeatureFlag.TRADE_REBALANCE, FeatureFlags.TRADE_REBALANCE, org.bukkit.FeatureFlag.VANILLA, FeatureFlags.VANILLA);
    private static transient /* synthetic */ String ghbAYHdlGE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Set<org.bukkit.FeatureFlag> requiredFeatures(FeatureDependant dependant) {
        FeatureFlagSet requiredFeatures = PaperFeatureFlagProviderImpl.getFeatureElement(dependant).requiredFeatures();
        return PaperFeatureFlagProviderImpl.fromNms(requiredFeatures);
    }

    public static Set<org.bukkit.FeatureFlag> fromNms(FeatureFlagSet flagSet) {
        HashSet<org.bukkit.FeatureFlag> flags = new HashSet<org.bukkit.FeatureFlag>();
        for (FeatureFlag nmsFlag : FeatureFlags.REGISTRY.names.values()) {
            if (!flagSet.contains(nmsFlag)) continue;
            flags.add((org.bukkit.FeatureFlag)FLAGS.inverse().get(nmsFlag));
        }
        return Collections.unmodifiableSet(flags);
    }

    static FeatureElement getFeatureElement(FeatureDependant dependant) {
        if (dependant instanceof EntityType) {
            EntityType entityType = (EntityType)dependant;
            return CraftEntityType.bukkitToMinecraft(entityType);
        }
        if (dependant instanceof PotionType) {
            PotionType potionType = (PotionType)dependant;
            return CraftPotionType.bukkitToMinecraft(potionType);
        }
        if (dependant instanceof GameRule) {
            GameRule gameRule = (GameRule)dependant;
            return () -> CraftGameRule.bukkitToMinecraft(gameRule).requiredFeatures();
        }
        throw new IllegalArgumentException(String.valueOf(dependant) + " is not a valid feature dependant");
    }
}

