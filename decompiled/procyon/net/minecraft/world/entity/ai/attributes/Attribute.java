// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class Attribute
{
    public static final Codec<Holder<Attribute>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Attribute>> STREAM_CODEC;
    private final double defaultValue;
    private boolean syncable;
    private final String descriptionId;
    public Sentiment sentiment;
    
    protected Attribute(final String descriptionId, final double defaultValue) {
        this.sentiment = Sentiment.POSITIVE;
        this.defaultValue = defaultValue;
        this.descriptionId = descriptionId;
    }
    
    public double getDefaultValue() {
        return this.defaultValue;
    }
    
    public boolean isClientSyncable() {
        return this.syncable;
    }
    
    public Attribute setSyncable(final boolean syncable) {
        this.syncable = syncable;
        return this;
    }
    
    public Attribute setSentiment(final Sentiment sentiment) {
        this.sentiment = sentiment;
        return this;
    }
    
    public double sanitizeValue(final double value) {
        return value;
    }
    
    public String getDescriptionId() {
        return this.descriptionId;
    }
    
    public ChatFormatting getStyle(final boolean isPositive) {
        return this.sentiment.getStyle(isPositive);
    }
    
    static {
        CODEC = BuiltInRegistries.ATTRIBUTE.holderByNameCodec();
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Attribute>>)Registries.ATTRIBUTE);
    }
    
    public enum Sentiment
    {
        POSITIVE, 
        NEUTRAL, 
        NEGATIVE;
        
        public ChatFormatting getStyle(final boolean isPositive) {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> isPositive ? ChatFormatting.BLUE : ChatFormatting.RED;
                case 1 -> ChatFormatting.GRAY;
                case 2 -> isPositive ? ChatFormatting.RED : ChatFormatting.BLUE;
            };
        }
    }
}
