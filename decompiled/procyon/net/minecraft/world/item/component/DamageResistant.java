// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.TagKey;

record DamageResistant(TagKey<DamageType> types) {
    public static final Codec<DamageResistant> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DamageResistant> STREAM_CODEC;
    
    public boolean isResistantTo(final DamageSource damageSource) {
        return damageSource.is(this.types);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).fieldOf("types").forGetter(DamageResistant::types)).apply(instance, DamageResistant::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, TagKey<Object>>)TagKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE), DamageResistant::types, DamageResistant::new);
    }
}
