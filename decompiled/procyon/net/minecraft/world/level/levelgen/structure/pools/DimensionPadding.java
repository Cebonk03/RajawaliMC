// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

record DimensionPadding(int bottom, int top) {
    private static final Codec<DimensionPadding> RECORD_CODEC;
    public static final Codec<DimensionPadding> CODEC;
    public static final DimensionPadding ZERO;
    
    public DimensionPadding(final int padding) {
        this(padding, padding);
    }
    
    public boolean hasEqualTopAndBottom() {
        return this.top == this.bottom;
    }
    
    static {
        RECORD_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.lenientOptionalFieldOf("bottom", 0).forGetter(padding -> padding.bottom), ExtraCodecs.NON_NEGATIVE_INT.lenientOptionalFieldOf("top", 0).forGetter(padding -> padding.top)).apply(instance, DimensionPadding::new));
        CODEC = Codec.either(ExtraCodecs.NON_NEGATIVE_INT, DimensionPadding.RECORD_CODEC).xmap(either -> either.map(DimensionPadding::new, Function.identity()), padding -> padding.hasEqualTopAndBottom() ? Either.left(padding.bottom) : Either.right(padding));
        ZERO = new DimensionPadding(0);
    }
}
