// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.function.Supplier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.ChatFormatting;
import java.util.function.Function;
import net.minecraft.util.StringRepresentable;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.network.FriendlyByteBuf;
import java.util.BitSet;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class FilterMask
{
    public static final Codec<FilterMask> CODEC;
    public static final FilterMask FULLY_FILTERED;
    public static final FilterMask PASS_THROUGH;
    public static final Style FILTERED_STYLE;
    static final MapCodec<FilterMask> PASS_THROUGH_CODEC;
    static final MapCodec<FilterMask> FULLY_FILTERED_CODEC;
    static final MapCodec<FilterMask> PARTIALLY_FILTERED_CODEC;
    private static final char HASH = '#';
    private final BitSet mask;
    private final Type type;
    
    private FilterMask(final BitSet mask, final Type type) {
        this.mask = mask;
        this.type = type;
    }
    
    private FilterMask(final BitSet mask) {
        this.mask = mask;
        this.type = Type.PARTIALLY_FILTERED;
    }
    
    public FilterMask(final int size) {
        this(new BitSet(size), Type.PARTIALLY_FILTERED);
    }
    
    private Type type() {
        return this.type;
    }
    
    private BitSet mask() {
        return this.mask;
    }
    
    public static FilterMask read(final FriendlyByteBuf buffer) {
        final Type type = buffer.readEnum(Type.class);
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> FilterMask.PASS_THROUGH;
            case 1 -> FilterMask.FULLY_FILTERED;
            case 2 -> new FilterMask(buffer.readBitSet(), Type.PARTIALLY_FILTERED);
        };
    }
    
    public static void write(final FriendlyByteBuf buffer, final FilterMask mask) {
        buffer.writeEnum(mask.type);
        if (mask.type == Type.PARTIALLY_FILTERED) {
            buffer.writeBitSet(mask.mask);
        }
    }
    
    public void setFiltered(final int bitIndex) {
        this.mask.set(bitIndex);
    }
    
    public String apply(final String text) {
        String s = null;
        switch (this.type.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                s = text;
                break;
            }
            case 1: {
                s = null;
                break;
            }
            case 2: {
                final char[] chars = text.toCharArray();
                for (int i = 0; i < chars.length && i < this.mask.length(); ++i) {
                    if (this.mask.get(i)) {
                        chars[i] = '#';
                    }
                }
                s = new String(chars);
                break;
            }
        }
        return s;
    }
    
    public Component applyWithFormatting(final String text) {
        Component literal = null;
        switch (this.type.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                literal = Component.literal(text);
                break;
            }
            case 1: {
                literal = null;
                break;
            }
            case 2: {
                final MutableComponent mutableComponent = Component.empty();
                int i = 0;
                boolean flag = this.mask.get(0);
                while (true) {
                    int i2 = flag ? this.mask.nextClearBit(i) : this.mask.nextSetBit(i);
                    i2 = ((i2 < 0) ? text.length() : i2);
                    if (i2 == i) {
                        break;
                    }
                    if (flag) {
                        mutableComponent.append(Component.literal(StringUtils.repeat('#', i2 - i)).withStyle(FilterMask.FILTERED_STYLE));
                    }
                    else {
                        mutableComponent.append(text.substring(i, i2));
                    }
                    flag = !flag;
                    i = i2;
                }
                literal = mutableComponent;
                break;
            }
        }
        return literal;
    }
    
    public boolean isEmpty() {
        return this.type == Type.PASS_THROUGH;
    }
    
    public boolean isFullyFiltered() {
        return this.type == Type.FULLY_FILTERED;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final FilterMask filterMask = (FilterMask)other;
            return this.mask.equals(filterMask.mask) && this.type == filterMask.type;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        final int hashCode = this.mask.hashCode();
        return 31 * hashCode + this.type.hashCode();
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(Type::values).dispatch((Function<? super FilterMask, ?>)FilterMask::type, (Function<? super Object, ? extends MapCodec<? extends FilterMask>>)Type::codec);
        FULLY_FILTERED = new FilterMask(new BitSet(0), Type.FULLY_FILTERED);
        PASS_THROUGH = new FilterMask(new BitSet(0), Type.PASS_THROUGH);
        FILTERED_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.filtered")));
        PASS_THROUGH_CODEC = MapCodec.unit(FilterMask.PASS_THROUGH);
        FULLY_FILTERED_CODEC = MapCodec.unit(FilterMask.FULLY_FILTERED);
        PARTIALLY_FILTERED_CODEC = ExtraCodecs.BIT_SET.xmap((Function<? super BitSet, ? extends FilterMask>)FilterMask::new, (Function<? super FilterMask, ? extends BitSet>)FilterMask::mask).fieldOf("value");
    }
    
    enum Type implements StringRepresentable
    {
        PASS_THROUGH("pass_through", () -> FilterMask.PASS_THROUGH_CODEC), 
        FULLY_FILTERED("fully_filtered", () -> FilterMask.FULLY_FILTERED_CODEC), 
        PARTIALLY_FILTERED("partially_filtered", () -> FilterMask.PARTIALLY_FILTERED_CODEC);
        
        private final String serializedName;
        private final Supplier<MapCodec<FilterMask>> codec;
        
        private Type(final String serializedName, final Supplier<MapCodec<FilterMask>> codec) {
            this.serializedName = serializedName;
            this.codec = codec;
        }
        
        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
        
        private MapCodec<FilterMask> codec() {
            return this.codec.get();
        }
    }
}
