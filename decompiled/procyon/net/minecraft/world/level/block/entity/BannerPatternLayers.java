// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.MutableComponent;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderGetter;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import java.util.Collection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import java.util.List;
import net.minecraft.world.item.component.TooltipProvider;

record BannerPatternLayers(List<Layer> layers) implements TooltipProvider {
    static final Logger LOGGER;
    public static final BannerPatternLayers EMPTY;
    public static final Codec<BannerPatternLayers> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, BannerPatternLayers> STREAM_CODEC;
    
    public BannerPatternLayers removeLast() {
        return new BannerPatternLayers(List.copyOf((Collection<? extends Layer>)this.layers.subList(0, this.layers.size() - 1)));
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        for (int i = 0; i < Math.min(this.layers().size(), 6); ++i) {
            tooltipAdder.accept(this.layers().get(i).description().withStyle(ChatFormatting.GRAY));
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY = new BannerPatternLayers(List.of());
        CODEC = Layer.CODEC.listOf().xmap((Function<? super List<Layer>, ? extends BannerPatternLayers>)BannerPatternLayers::new, (Function<? super BannerPatternLayers, ? extends List<Layer>>)BannerPatternLayers::layers);
        STREAM_CODEC = Layer.STREAM_CODEC.apply(ByteBufCodecs.list()).map((Function<? super List<Layer>, ? extends BannerPatternLayers>)BannerPatternLayers::new, (Function<? super BannerPatternLayers, ? extends List<Layer>>)BannerPatternLayers::layers);
    }
    
    public static class Builder
    {
        private final ImmutableList.Builder<Layer> layers;
        
        public Builder() {
            this.layers = ImmutableList.builder();
        }
        
        @Deprecated
        public Builder addIfRegistered(final HolderGetter<BannerPattern> patterns, final ResourceKey<BannerPattern> patternKey, final DyeColor color) {
            final Optional<Holder.Reference<BannerPattern>> optional = patterns.get(patternKey);
            if (optional.isEmpty()) {
                BannerPatternLayers.LOGGER.warn("Unable to find banner pattern with id: '{}'", patternKey.identifier());
                return this;
            }
            return this.add(optional.get(), color);
        }
        
        public Builder add(final Holder<BannerPattern> pattern, final DyeColor color) {
            return this.add(new Layer(pattern, color));
        }
        
        public Builder add(final Layer layer) {
            this.layers.add(layer);
            return this;
        }
        
        public Builder addAll(final BannerPatternLayers layers) {
            this.layers.addAll(layers.layers);
            return this;
        }
        
        public BannerPatternLayers build() {
            return new BannerPatternLayers(this.layers.build());
        }
    }
    
    record Layer(Holder<BannerPattern> pattern, DyeColor color) {
        public static final Codec<Layer> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Layer> STREAM_CODEC;
        
        public MutableComponent description() {
            final String string = this.pattern.value().translationKey();
            return Component.translatable(string + "." + this.color.getName());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BannerPattern.CODEC.fieldOf("pattern").forGetter(Layer::pattern), DyeColor.CODEC.fieldOf("color").forGetter(Layer::color)).apply(instance, Layer::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<BannerPattern>>)BannerPattern.STREAM_CODEC, Layer::pattern, (StreamCodec<? super RegistryFriendlyByteBuf, DyeColor>)DyeColor.STREAM_CODEC, Layer::color, Layer::new);
        }
    }
}
