// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.alchemy;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Iterator;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureElement;

public class Potion implements FeatureElement
{
    public static final Codec<Holder<Potion>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Potion>> STREAM_CODEC;
    private final String name;
    private final List<MobEffectInstance> effects;
    private FeatureFlagSet requiredFeatures;
    
    public Potion(final String name, final MobEffectInstance... effects) {
        this.requiredFeatures = FeatureFlags.VANILLA_SET;
        this.name = name;
        this.effects = List.of(effects);
    }
    
    public Potion requiredFeatures(final FeatureFlag... requiredFeatures) {
        this.requiredFeatures = FeatureFlags.REGISTRY.subset(requiredFeatures);
        return this;
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    public List<MobEffectInstance> getEffects() {
        return this.effects;
    }
    
    public String name() {
        return this.name;
    }
    
    public boolean hasInstantEffects() {
        for (final MobEffectInstance mobEffectInstance : this.effects) {
            if (mobEffectInstance.getEffect().value().isInstantenous()) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = BuiltInRegistries.POTION.holderByNameCodec();
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Potion>>)Registries.POTION);
    }
}
