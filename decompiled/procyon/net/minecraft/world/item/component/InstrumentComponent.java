// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.EitherHolder;

record InstrumentComponent(EitherHolder<Instrument> instrument) implements TooltipProvider {
    public static final Codec<InstrumentComponent> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, InstrumentComponent> STREAM_CODEC;
    
    public InstrumentComponent(final Holder<Instrument> instrument) {
        this(new EitherHolder<Instrument>(instrument));
    }
    
    @Deprecated
    public InstrumentComponent(final ResourceKey<Instrument> instrument) {
        this(new EitherHolder<Instrument>(instrument));
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final HolderLookup.Provider provider = context.registries();
        if (provider != null) {
            this.unwrap(provider).ifPresent(holder -> {
                final Component component = ComponentUtils.mergeStyles(holder.value().description(), Style.EMPTY.withColor(ChatFormatting.GRAY));
                tooltipAdder.accept(component);
            });
        }
    }
    
    public Optional<Holder<Instrument>> unwrap(final HolderLookup.Provider registries) {
        return this.instrument.unwrap(registries);
    }
    
    static {
        CODEC = EitherHolder.codec(Registries.INSTRUMENT, Instrument.CODEC).xmap((Function<? super EitherHolder<Instrument>, ? extends InstrumentComponent>)InstrumentComponent::new, (Function<? super InstrumentComponent, ? extends EitherHolder<Instrument>>)InstrumentComponent::instrument);
        STREAM_CODEC = EitherHolder.streamCodec(Registries.INSTRUMENT, Instrument.STREAM_CODEC).map((Function<? super EitherHolder<Instrument>, ? extends InstrumentComponent>)InstrumentComponent::new, (Function<? super InstrumentComponent, ? extends EitherHolder<Instrument>>)InstrumentComponent::instrument);
    }
}
