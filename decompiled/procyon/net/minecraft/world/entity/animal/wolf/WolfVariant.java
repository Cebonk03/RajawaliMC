// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.wolf;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.ClientAsset;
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
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.PriorityProvider;

record WolfVariant(AssetInfo assetInfo, SpawnPrioritySelectors spawnConditions) implements PriorityProvider<SpawnContext, SpawnCondition> {
    public static final Codec<WolfVariant> DIRECT_CODEC;
    public static final Codec<WolfVariant> NETWORK_CODEC;
    public static final Codec<Holder<WolfVariant>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<WolfVariant>> STREAM_CODEC;
    
    private WolfVariant(final AssetInfo assetInfo) {
        this(assetInfo, SpawnPrioritySelectors.EMPTY);
    }
    
    @Override
    public List<Selector<SpawnContext, SpawnCondition>> selectors() {
        return this.spawnConditions.selectors();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(AssetInfo.CODEC.fieldOf("assets").forGetter(WolfVariant::assetInfo), SpawnPrioritySelectors.CODEC.fieldOf("spawn_conditions").forGetter(WolfVariant::spawnConditions)).apply(instance, WolfVariant::new));
        NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(AssetInfo.CODEC.fieldOf("assets").forGetter(WolfVariant::assetInfo)).apply(instance, WolfVariant::new));
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.WOLF_VARIANT);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<WolfVariant>>)Registries.WOLF_VARIANT);
    }
    
    record AssetInfo(ClientAsset.ResourceTexture wild, ClientAsset.ResourceTexture tame, ClientAsset.ResourceTexture angry) {
        public static final Codec<AssetInfo> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ClientAsset.ResourceTexture.CODEC.fieldOf("wild").forGetter(AssetInfo::wild), ClientAsset.ResourceTexture.CODEC.fieldOf("tame").forGetter(AssetInfo::tame), ClientAsset.ResourceTexture.CODEC.fieldOf("angry").forGetter(AssetInfo::angry)).apply(instance, AssetInfo::new));
        }
    }
}
