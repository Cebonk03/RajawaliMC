// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.DataResult;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;

record TransmuteResult(Holder<Item> item, int count, DataComponentPatch components) {
    private static final Codec<TransmuteResult> FULL_CODEC;
    public static final Codec<TransmuteResult> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TransmuteResult> STREAM_CODEC;
    
    public TransmuteResult(final Item item) {
        this(item.builtInRegistryHolder(), 1, DataComponentPatch.EMPTY);
    }
    
    private static DataResult<TransmuteResult> validate(final TransmuteResult result) {
        return ItemStack.validateStrict(new ItemStack(result.item, result.count, result.components)).map(stack -> result);
    }
    
    public ItemStack apply(final ItemStack stack) {
        return this.apply(stack, true);
    }
    
    public ItemStack apply(final ItemStack stack, final boolean applyComponents) {
        final ItemStack itemStack = stack.transmuteCopy(this.item.value(), this.count);
        if (applyComponents) {
            itemStack.applyComponents(this.components);
        }
        return itemStack;
    }
    
    public boolean isResultUnchanged(final ItemStack stack) {
        final ItemStack itemStack = this.apply(stack);
        return itemStack.getCount() == 1 && ItemStack.isSameItemSameComponents(stack, itemStack);
    }
    
    public SlotDisplay display() {
        return new SlotDisplay.ItemStackSlotDisplay(new ItemStack(this.item, this.count, this.components));
    }
    
    static {
        FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Item.CODEC.fieldOf("id").forGetter(TransmuteResult::item), ExtraCodecs.intRange(1, 99).optionalFieldOf("count", 1).forGetter(TransmuteResult::count), DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(TransmuteResult::components)).apply(instance, TransmuteResult::new));
        CODEC = Codec.withAlternative(TransmuteResult.FULL_CODEC, Item.CODEC, holder -> new TransmuteResult(holder.value())).validate(TransmuteResult::validate);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Item>>)Item.STREAM_CODEC, TransmuteResult::item, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, TransmuteResult::count, (StreamCodec<? super RegistryFriendlyByteBuf, DataComponentPatch>)DataComponentPatch.STREAM_CODEC, TransmuteResult::components, TransmuteResult::new);
    }
}
