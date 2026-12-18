// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;

record Repairable(HolderSet<Item> items) {
    public static final Codec<Repairable> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Repairable> STREAM_CODEC;
    
    public boolean isValidRepairItem(final ItemStack stack) {
        return stack.is(this.items);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("items").forGetter(Repairable::items)).apply(instance, Repairable::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, HolderSet<Object>>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.ITEM), Repairable::items, Repairable::new);
    }
}
