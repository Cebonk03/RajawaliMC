// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.trading;

import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.function.Function;
import net.minecraft.util.Mth;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public class MerchantOffer
{
    public static final Codec<MerchantOffer> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffer> STREAM_CODEC;
    public ItemCost baseCostA;
    public Optional<ItemCost> costB;
    public final ItemStack result;
    public int uses;
    public int maxUses;
    public boolean rewardExp;
    public int specialPriceDiff;
    public int demand;
    public float priceMultiplier;
    public int xp;
    public boolean ignoreDiscounts;
    @Nullable
    private CraftMerchantRecipe bukkitHandle;
    
    public CraftMerchantRecipe asBukkit() {
        return (this.bukkitHandle == null) ? (this.bukkitHandle = new CraftMerchantRecipe(this)) : this.bukkitHandle;
    }
    
    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int uses, final int maxUses, final int experience, final float priceMultiplier, final int demand, final boolean ignoreDiscounts, final CraftMerchantRecipe bukkit) {
        this(baseCostA, costB, result, uses, maxUses, experience, priceMultiplier, demand);
        this.ignoreDiscounts = ignoreDiscounts;
        this.bukkitHandle = bukkit;
    }
    
    private MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int _uses, final int maxUses, final boolean rewardExp, final int specialPriceDiff, final int demand, final float priceMultiplier, final int xp, final boolean ignoreDiscounts) {
        this.baseCostA = baseCostA;
        this.costB = costB;
        this.result = result;
        this.uses = _uses;
        this.maxUses = maxUses;
        this.rewardExp = rewardExp;
        this.specialPriceDiff = specialPriceDiff;
        this.demand = demand;
        this.priceMultiplier = priceMultiplier;
        this.xp = xp;
        this.ignoreDiscounts = ignoreDiscounts;
    }
    
    public MerchantOffer(final ItemCost baseCostA, final ItemStack result, final int maxUses, final int xp, final float priceMultiplier) {
        this(baseCostA, Optional.empty(), result, maxUses, xp, priceMultiplier);
    }
    
    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int maxUses, final int xp, final float priceMultiplier) {
        this(baseCostA, costB, result, 0, maxUses, xp, priceMultiplier);
    }
    
    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int _uses, final int maxUses, final int xp, final float priceMultiplier) {
        this(baseCostA, costB, result, _uses, maxUses, xp, priceMultiplier, 0);
    }
    
    public MerchantOffer(final ItemCost baseCostA, final Optional<ItemCost> costB, final ItemStack result, final int _uses, final int maxUses, final int xp, final float priceMultiplier, final int demand) {
        this(baseCostA, costB, result, _uses, maxUses, true, 0, demand, priceMultiplier, xp, false);
    }
    
    private MerchantOffer(final MerchantOffer other) {
        this(other.baseCostA, other.costB, other.result.copy(), other.uses, other.maxUses, other.rewardExp, other.specialPriceDiff, other.demand, other.priceMultiplier, other.xp, other.ignoreDiscounts);
    }
    
    public ItemStack getBaseCostA() {
        return this.baseCostA.itemStack();
    }
    
    public ItemStack getCostA() {
        return this.baseCostA.itemStack().copyWithCount(this.getModifiedCostCount(this.baseCostA));
    }
    
    private int getModifiedCostCount(final ItemCost itemCost) {
        final int count = itemCost.count();
        final int max = Math.max(0, Mth.floor(count * this.demand * this.priceMultiplier));
        return Mth.clamp(count + max + this.specialPriceDiff, 1, itemCost.itemStack().getMaxStackSize());
    }
    
    public ItemStack getCostB() {
        return this.costB.map((Function<? super ItemCost, ? extends ItemStack>)ItemCost::itemStack).orElse(ItemStack.EMPTY);
    }
    
    public ItemCost getItemCostA() {
        return this.baseCostA;
    }
    
    public Optional<ItemCost> getItemCostB() {
        return this.costB;
    }
    
    public ItemStack getResult() {
        return this.result;
    }
    
    public void updateDemand() {
        this.demand = this.demand + this.uses - (this.maxUses - this.uses);
        if (GlobalConfiguration.get().misc.preventNegativeVillagerDemand) {
            this.demand = Math.max(0, this.demand);
        }
    }
    
    public ItemStack assemble() {
        return this.result.copy();
    }
    
    public int getUses() {
        return this.uses;
    }
    
    public void resetUses() {
        this.uses = 0;
    }
    
    public int getMaxUses() {
        return this.maxUses;
    }
    
    public void increaseUses() {
        ++this.uses;
    }
    
    public int getDemand() {
        return this.demand;
    }
    
    public void addToSpecialPriceDiff(final int add) {
        this.specialPriceDiff += add;
    }
    
    public void resetSpecialPriceDiff() {
        this.specialPriceDiff = 0;
    }
    
    public int getSpecialPriceDiff() {
        return this.specialPriceDiff;
    }
    
    public void setSpecialPriceDiff(final int price) {
        this.specialPriceDiff = price;
    }
    
    public float getPriceMultiplier() {
        return this.priceMultiplier;
    }
    
    public int getXp() {
        return this.xp;
    }
    
    public boolean isOutOfStock() {
        return this.uses >= this.maxUses;
    }
    
    public void setToOutOfStock() {
        this.uses = this.maxUses;
    }
    
    public boolean needsRestock() {
        return this.uses > 0;
    }
    
    public boolean shouldRewardExp() {
        return this.rewardExp;
    }
    
    public boolean satisfiedBy(final ItemStack playerOfferA, final ItemStack playerOfferB) {
        return this.baseCostA.test(playerOfferA) && playerOfferA.getCount() >= this.getModifiedCostCount(this.baseCostA) && (this.costB.isPresent() ? (this.costB.get().test(playerOfferB) && playerOfferB.getCount() >= this.costB.get().count()) : playerOfferB.isEmpty());
    }
    
    public boolean take(final ItemStack playerOfferA, final ItemStack playerOfferB) {
        if (!this.satisfiedBy(playerOfferA, playerOfferB)) {
            return false;
        }
        if (!this.getCostA().isEmpty()) {
            playerOfferA.shrink(this.getCostA().getCount());
        }
        if (!this.getCostB().isEmpty()) {
            playerOfferB.shrink(this.getCostB().getCount());
        }
        return true;
    }
    
    public MerchantOffer copy() {
        return new MerchantOffer(this);
    }
    
    private static void writeToStream(final RegistryFriendlyByteBuf buffer, final MerchantOffer offer) {
        ItemCost.STREAM_CODEC.encode(buffer, offer.getItemCostA());
        ItemStack.STREAM_CODEC.encode(buffer, offer.getResult());
        ItemCost.OPTIONAL_STREAM_CODEC.encode(buffer, offer.getItemCostB());
        buffer.writeBoolean(offer.isOutOfStock());
        buffer.writeInt(offer.getUses());
        buffer.writeInt(offer.getMaxUses());
        buffer.writeInt(offer.getXp());
        buffer.writeInt(offer.getSpecialPriceDiff());
        buffer.writeFloat(offer.getPriceMultiplier());
        buffer.writeInt(offer.getDemand());
    }
    
    public static MerchantOffer createFromStream(final RegistryFriendlyByteBuf buffer) {
        final ItemCost itemCost = ItemCost.STREAM_CODEC.decode(buffer);
        final ItemStack itemStack = ItemStack.STREAM_CODEC.decode(buffer);
        final Optional<ItemCost> optional = ItemCost.OPTIONAL_STREAM_CODEC.decode(buffer);
        final boolean _boolean = buffer.readBoolean();
        final int _int = buffer.readInt();
        final int _int2 = buffer.readInt();
        final int _int3 = buffer.readInt();
        final int _int4 = buffer.readInt();
        final float _float = buffer.readFloat();
        final int _int5 = buffer.readInt();
        final MerchantOffer merchantOffer = new MerchantOffer(itemCost, optional, itemStack, _int, _int2, _int3, _float, _int5);
        if (_boolean) {
            merchantOffer.setToOutOfStock();
        }
        merchantOffer.setSpecialPriceDiff(_int4);
        return merchantOffer;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ItemCost.CODEC.fieldOf("buy").forGetter(merchantOffer -> merchantOffer.baseCostA), ItemCost.CODEC.lenientOptionalFieldOf("buyB").forGetter(merchantOffer -> merchantOffer.costB), ItemStack.CODEC.fieldOf("sell").forGetter(merchantOffer -> merchantOffer.result), Codec.INT.lenientOptionalFieldOf("uses", 0).forGetter(merchantOffer -> merchantOffer.uses), Codec.INT.lenientOptionalFieldOf("maxUses", 4).forGetter(merchantOffer -> merchantOffer.maxUses), Codec.BOOL.lenientOptionalFieldOf("rewardExp", true).forGetter(merchantOffer -> merchantOffer.rewardExp), Codec.INT.lenientOptionalFieldOf("specialPrice", 0).forGetter(merchantOffer -> merchantOffer.specialPriceDiff), Codec.INT.lenientOptionalFieldOf("demand", 0).forGetter(merchantOffer -> merchantOffer.demand), Codec.FLOAT.lenientOptionalFieldOf("priceMultiplier", 0.0f).forGetter(merchantOffer -> merchantOffer.priceMultiplier), Codec.INT.lenientOptionalFieldOf("xp", 1).forGetter(merchantOffer -> merchantOffer.xp), Codec.BOOL.lenientOptionalFieldOf("Paper.IgnoreDiscounts", false).forGetter(merchantOffer -> merchantOffer.ignoreDiscounts)).apply(instance, MerchantOffer::new));
        STREAM_CODEC = StreamCodec.of(MerchantOffer::writeToStream, MerchantOffer::createFromStream);
    }
}
