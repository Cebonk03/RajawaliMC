// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import java.util.List;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import it.unimi.dsi.fastutil.objects.ReferenceSortedSets;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import java.util.SequencedSet;

record TooltipDisplay(boolean hideTooltip, SequencedSet<DataComponentType<?>> hiddenComponents) {
    private static final Codec<SequencedSet<DataComponentType<?>>> COMPONENT_SET_CODEC;
    public static final Codec<TooltipDisplay> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TooltipDisplay> STREAM_CODEC;
    public static final TooltipDisplay DEFAULT;
    
    public TooltipDisplay withHidden(final DataComponentType<?> component, final boolean isHidden) {
        if (this.hiddenComponents.contains(component) == isHidden) {
            return this;
        }
        final SequencedSet<DataComponentType<?>> set = new ReferenceLinkedOpenHashSet<DataComponentType<?>>(this.hiddenComponents);
        if (isHidden) {
            set.add(component);
        }
        else {
            set.remove(component);
        }
        return new TooltipDisplay(this.hideTooltip, set);
    }
    
    public boolean shows(final DataComponentType<?> component) {
        return !this.hideTooltip && !this.hiddenComponents.contains(component);
    }
    
    static {
        COMPONENT_SET_CODEC = DataComponentType.CODEC.listOf().xmap((Function<? super List<DataComponentType<?>>, ? extends SequencedSet<DataComponentType<?>>>)ReferenceLinkedOpenHashSet::new, (Function<? super SequencedSet<DataComponentType<?>>, ? extends List<DataComponentType<?>>>)List::copyOf);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("hide_tooltip", false).forGetter(TooltipDisplay::hideTooltip), TooltipDisplay.COMPONENT_SET_CODEC.optionalFieldOf("hidden_components", (SequencedSet<DataComponentType<?>>)ReferenceSortedSets.emptySet()).forGetter(TooltipDisplay::hiddenComponents)).apply(instance, TooltipDisplay::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, TooltipDisplay::hideTooltip, (StreamCodec<? super RegistryFriendlyByteBuf, SequencedSet>)DataComponentType.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, DataComponentType<?>, T2>)ByteBufCodecs.collection((IntFunction<O>)ReferenceLinkedOpenHashSet::new)), TooltipDisplay::hiddenComponents, TooltipDisplay::new);
        DEFAULT = new TooltipDisplay(false, (SequencedSet<DataComponentType<?>>)ReferenceSortedSets.emptySet());
    }
}
