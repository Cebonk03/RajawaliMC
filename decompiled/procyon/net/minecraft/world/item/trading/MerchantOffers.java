// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.trading;

import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import java.util.List;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import java.util.Collection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.ArrayList;

public class MerchantOffers extends ArrayList<MerchantOffer>
{
    public static final Codec<MerchantOffers> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffers> STREAM_CODEC;
    
    public MerchantOffers() {
    }
    
    private MerchantOffers(final int size) {
        super(size);
    }
    
    private MerchantOffers(final Collection<MerchantOffer> offers) {
        super(offers);
    }
    
    public MerchantOffer getRecipeFor(final ItemStack stackA, final ItemStack stackB, final int index) {
        if (index > 0 && index < this.size()) {
            final MerchantOffer merchantOffer = this.get(index);
            return merchantOffer.satisfiedBy(stackA, stackB) ? merchantOffer : null;
        }
        for (int i = 0; i < this.size(); ++i) {
            final MerchantOffer merchantOffer2 = this.get(i);
            if (merchantOffer2.satisfiedBy(stackA, stackB)) {
                return merchantOffer2;
            }
        }
        return null;
    }
    
    public MerchantOffers copy() {
        final MerchantOffers list = new MerchantOffers(this.size());
        for (final MerchantOffer merchantOffer : this) {
            list.add(merchantOffer.copy());
        }
        return list;
    }
    
    static {
        CODEC = MerchantOffer.CODEC.listOf().optionalFieldOf("Recipes", List.of()).xmap((Function<? super List<MerchantOffer>, ? extends MerchantOffers>)MerchantOffers::new, (Function<? super MerchantOffers, ? extends List<MerchantOffer>>)Function.identity()).codec();
        STREAM_CODEC = MerchantOffer.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, MerchantOffer, MerchantOffers>)ByteBufCodecs.collection((IntFunction<O>)MerchantOffers::new));
    }
}
