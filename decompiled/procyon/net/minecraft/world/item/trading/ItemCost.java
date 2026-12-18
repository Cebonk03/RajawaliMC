// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.trading;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.ItemLike;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;

record ItemCost(Holder<Item> item, int count, DataComponentExactPredicate components, ItemStack itemStack) {
    public static final Codec<ItemCost> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemCost> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<ItemCost>> OPTIONAL_STREAM_CODEC;
    
    public ItemCost(final ItemLike item) {
        this(item, 1);
    }
    
    public ItemCost(final ItemLike item, final int count) {
        this(item.asItem().builtInRegistryHolder(), count, DataComponentExactPredicate.EMPTY);
    }
    
    public ItemCost(final Holder<Item> item, final int count, final DataComponentExactPredicate components) {
        this(item, count, components, createStack(item, count, components));
    }
    
    public ItemCost withComponents(final UnaryOperator<DataComponentExactPredicate.Builder> components) {
        return new ItemCost(this.item, this.count, components.apply(DataComponentExactPredicate.builder()).build());
    }
    
    private static ItemStack createStack(final Holder<Item> item, final int count, final DataComponentExactPredicate components) {
        return new ItemStack(item, count, components.asPatch());
    }
    
    public boolean test(final ItemStack stack) {
        return stack.is(this.item) && this.components.test((DataComponentGetter)stack);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Item.CODEC.fieldOf("id").forGetter(ItemCost::item), ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(ItemCost::count), DataComponentExactPredicate.CODEC.optionalFieldOf("components", DataComponentExactPredicate.EMPTY).forGetter(ItemCost::components)).apply(instance, ItemCost::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Item>>)Item.STREAM_CODEC, ItemCost::item, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ItemCost::count, (StreamCodec<? super RegistryFriendlyByteBuf, DataComponentExactPredicate>)DataComponentExactPredicate.STREAM_CODEC, ItemCost::components, ItemCost::new);
        OPTIONAL_STREAM_CODEC = ItemCost.STREAM_CODEC.apply(ByteBufCodecs::optional);
    }
}
