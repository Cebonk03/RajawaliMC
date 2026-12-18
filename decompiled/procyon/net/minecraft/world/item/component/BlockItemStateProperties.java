// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.Property;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.Map;

record BlockItemStateProperties(Map<String, String> properties) implements TooltipProvider {
    public static final BlockItemStateProperties EMPTY;
    public static final Codec<BlockItemStateProperties> CODEC;
    private static final StreamCodec<ByteBuf, Map<String, String>> PROPERTIES_STREAM_CODEC;
    public static final StreamCodec<ByteBuf, BlockItemStateProperties> STREAM_CODEC;
    
    public <T extends Comparable<T>> BlockItemStateProperties with(final Property<T> property, final T value) {
        return new BlockItemStateProperties(Util.copyAndPut(this.properties, property.getName(), property.getName(value)));
    }
    
    public <T extends Comparable<T>> BlockItemStateProperties with(final Property<T> property, final BlockState state) {
        return this.with(property, (T)state.getValue((Property<T>)property));
    }
    
    public <T extends Comparable<T>> T get(final Property<T> property) {
        final String string = this.properties.get(property.getName());
        return (T)((string == null) ? null : ((T)property.getValue(string).orElse(null)));
    }
    
    public BlockState apply(BlockState state) {
        final StateDefinition<Block, BlockState> stateDefinition = state.getBlock().getStateDefinition();
        for (final Map.Entry<String, String> entry : this.properties.entrySet()) {
            final Property<?> property = stateDefinition.getProperty(entry.getKey());
            if (property != null) {
                state = updateState(state, property, entry.getValue());
            }
        }
        return state;
    }
    
    private static <T extends Comparable<T>> BlockState updateState(final BlockState state, final Property<T> property, final String propertyName) {
        return property.getValue(propertyName).map(value -> ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)property, value)).orElse(state);
    }
    
    public boolean isEmpty() {
        return this.properties.isEmpty();
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final Integer integer = this.get((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
        if (integer != null) {
            tooltipAdder.accept(Component.translatable("container.beehive.honey", integer, 5).withStyle(ChatFormatting.GRAY));
        }
    }
    
    static {
        EMPTY = new BlockItemStateProperties(Map.of());
        CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING).xmap((Function<? super Object, ? extends BlockItemStateProperties>)BlockItemStateProperties::new, (Function<? super BlockItemStateProperties, ?>)BlockItemStateProperties::properties);
        PROPERTIES_STREAM_CODEC = ByteBufCodecs.map((IntFunction<? extends Map<String, String>>)Object2ObjectOpenHashMap::new, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8);
        STREAM_CODEC = BlockItemStateProperties.PROPERTIES_STREAM_CODEC.map((Function<? super Map<String, String>, ? extends BlockItemStateProperties>)BlockItemStateProperties::new, (Function<? super BlockItemStateProperties, ? extends Map<String, String>>)BlockItemStateProperties::properties);
    }
}
