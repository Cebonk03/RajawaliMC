// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.PriorityProvider;

record FrogVariant(ClientAsset.ResourceTexture assetInfo, SpawnPrioritySelectors spawnConditions) implements PriorityProvider<SpawnContext, SpawnCondition> {
    public static final Codec<FrogVariant> DIRECT_CODEC;
    public static final Codec<FrogVariant> NETWORK_CODEC;
    public static final Codec<Holder<FrogVariant>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<FrogVariant>> STREAM_CODEC;
    
    private FrogVariant(final ClientAsset.ResourceTexture assetInfo) {
        this(assetInfo, SpawnPrioritySelectors.EMPTY);
    }
    
    @Override
    public List<Selector<SpawnContext, SpawnCondition>> selectors() {
        return this.spawnConditions.selectors();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClientAsset.ResourceTexture.DEFAULT_FIELD_CODEC.forGetter(FrogVariant::assetInfo), SpawnPrioritySelectors.CODEC.fieldOf("spawn_conditions").forGetter(FrogVariant::spawnConditions)).apply(instance, FrogVariant::new));
        NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClientAsset.ResourceTexture.DEFAULT_FIELD_CODEC.forGetter(FrogVariant::assetInfo)).apply(instance, FrogVariant::new));
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.FROG_VARIANT);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<FrogVariant>>)Registries.FROG_VARIANT);
    }
}
