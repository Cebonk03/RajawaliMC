// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.cow;

import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.PriorityProvider;

record CowVariant(ModelAndTexture<ModelType> modelAndTexture, SpawnPrioritySelectors spawnConditions) implements PriorityProvider<SpawnContext, SpawnCondition> {
    public static final Codec<CowVariant> DIRECT_CODEC;
    public static final Codec<CowVariant> NETWORK_CODEC;
    public static final Codec<Holder<CowVariant>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<CowVariant>> STREAM_CODEC;
    
    private CowVariant(final ModelAndTexture<ModelType> modelAndTexture) {
        this(modelAndTexture, SpawnPrioritySelectors.EMPTY);
    }
    
    @Override
    public List<Selector<SpawnContext, SpawnCondition>> selectors() {
        return this.spawnConditions.selectors();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ModelAndTexture.codec(ModelType.CODEC, ModelType.NORMAL).forGetter(CowVariant::modelAndTexture), SpawnPrioritySelectors.CODEC.fieldOf("spawn_conditions").forGetter(CowVariant::spawnConditions)).apply(instance, CowVariant::new));
        NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(ModelAndTexture.codec(ModelType.CODEC, ModelType.NORMAL).forGetter(CowVariant::modelAndTexture)).apply(instance, CowVariant::new));
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.COW_VARIANT);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<CowVariant>>)Registries.COW_VARIANT);
    }
    
    public enum ModelType implements StringRepresentable
    {
        NORMAL("normal"), 
        COLD("cold"), 
        WARM("warm");
        
        public static final Codec<ModelType> CODEC;
        private final String name;
        
        private ModelType(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(ModelType::values);
        }
    }
}
