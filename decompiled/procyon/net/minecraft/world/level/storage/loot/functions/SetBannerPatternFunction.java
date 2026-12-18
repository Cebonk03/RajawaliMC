// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.Holder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import com.mojang.serialization.MapCodec;

public class SetBannerPatternFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetBannerPatternFunction> CODEC;
    private final BannerPatternLayers patterns;
    private final boolean append;
    
    SetBannerPatternFunction(final List<LootItemCondition> predicates, final BannerPatternLayers patterns, final boolean append) {
        super(predicates);
        this.patterns = patterns;
        this.append = append;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        if (this.append) {
            stack.update(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY, this.patterns, (bannerPatternLayers, bannerPatternLayers1) -> new BannerPatternLayers.Builder().addAll(bannerPatternLayers).addAll(bannerPatternLayers1).build());
        }
        else {
            stack.set(DataComponents.BANNER_PATTERNS, this.patterns);
        }
        return stack;
    }
    
    @Override
    public LootItemFunctionType<SetBannerPatternFunction> getType() {
        return LootItemFunctions.SET_BANNER_PATTERN;
    }
    
    public static Builder setBannerPattern(final boolean append) {
        return new Builder(append);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, BannerPatternLayers, Boolean>)instance.group(BannerPatternLayers.CODEC.fieldOf("patterns").forGetter(setBannerPatternFunction -> setBannerPatternFunction.patterns), Codec.BOOL.fieldOf("append").forGetter(setBannerPatternFunction -> setBannerPatternFunction.append))).apply(instance, SetBannerPatternFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final BannerPatternLayers.Builder patterns;
        private final boolean append;
        
        Builder(final boolean append) {
            this.patterns = new BannerPatternLayers.Builder();
            this.append = append;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetBannerPatternFunction(this.getConditions(), this.patterns.build(), this.append);
        }
        
        public Builder addPattern(final Holder<BannerPattern> pattern, final DyeColor color) {
            this.patterns.add(pattern, color);
            return this;
        }
    }
}
