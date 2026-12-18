// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import net.minecraft.network.codec.ByteBufCodecs;
import org.bukkit.craftbukkit.advancement.CraftAdvancement;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

record AdvancementHolder(Identifier id, Advancement value) {
    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementHolder> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, List<AdvancementHolder>> LIST_STREAM_CODEC;
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final AdvancementHolder advancementHolder) {
                if (this.id.equals(advancementHolder.id)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
    
    @Override
    public String toString() {
        return this.id.toString();
    }
    
    public final org.bukkit.advancement.Advancement toBukkit() {
        return new CraftAdvancement(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Identifier>)Identifier.STREAM_CODEC, AdvancementHolder::id, (StreamCodec<? super RegistryFriendlyByteBuf, Advancement>)Advancement.STREAM_CODEC, AdvancementHolder::value, AdvancementHolder::new);
        LIST_STREAM_CODEC = AdvancementHolder.STREAM_CODEC.apply(ByteBufCodecs.list());
    }
}
