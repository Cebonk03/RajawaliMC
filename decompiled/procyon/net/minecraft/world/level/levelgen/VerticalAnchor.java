// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public interface VerticalAnchor
{
    public static final Codec<VerticalAnchor> CODEC = Codec.xor(Absolute.CODEC, Codec.xor(AboveBottom.CODEC, BelowTop.CODEC)).xmap((Function<? super Either<Absolute, Either<AboveBottom, BelowTop>>, ? extends VerticalAnchor>)VerticalAnchor::merge, (Function<? super VerticalAnchor, ? extends Either<Absolute, Either<AboveBottom, BelowTop>>>)VerticalAnchor::split);
    public static final VerticalAnchor BOTTOM = aboveBottom(0);
    public static final VerticalAnchor TOP = belowTop(0);
    
    default VerticalAnchor absolute(final int value) {
        return new Absolute(value);
    }
    
    default VerticalAnchor aboveBottom(final int value) {
        return new AboveBottom(value);
    }
    
    default VerticalAnchor belowTop(final int value) {
        return new BelowTop(value);
    }
    
    default VerticalAnchor bottom() {
        return VerticalAnchor.BOTTOM;
    }
    
    default VerticalAnchor top() {
        return VerticalAnchor.TOP;
    }
    
    default VerticalAnchor merge(final Either<Absolute, Either<AboveBottom, BelowTop>> anchor) {
        return anchor.map((Function<? super Absolute, ? extends VerticalAnchor>)Function.identity(), (Function<? super Either<AboveBottom, BelowTop>, ? extends VerticalAnchor>)Either::unwrap);
    }
    
    default Either<Absolute, Either<AboveBottom, BelowTop>> split(final VerticalAnchor anchor) {
        return (anchor instanceof Absolute) ? Either.left(anchor) : Either.right((anchor instanceof AboveBottom) ? Either.left(anchor) : Either.right(anchor));
    }
    
    int resolveY(final WorldGenerationContext p0);
    
    record AboveBottom(int offset) implements VerticalAnchor {
        public static final Codec<AboveBottom> CODEC;
        
        @Override
        public int resolveY(final WorldGenerationContext context) {
            return context.getMinGenY() + this.offset;
        }
        
        @Override
        public String toString() {
            return this.offset + " above bottom";
        }
        
        static {
            CODEC = Codec.intRange(-2032, 2031).fieldOf("above_bottom").xmap((Function<? super Integer, ? extends AboveBottom>)AboveBottom::new, (Function<? super AboveBottom, ? extends Integer>)AboveBottom::offset).codec();
        }
    }
    
    record Absolute(int y) implements VerticalAnchor {
        public static final Codec<Absolute> CODEC;
        
        @Override
        public int resolveY(final WorldGenerationContext context) {
            return this.y;
        }
        
        @Override
        public String toString() {
            return this.y + " absolute";
        }
        
        static {
            CODEC = Codec.intRange(-2032, 2031).fieldOf("absolute").xmap((Function<? super Integer, ? extends Absolute>)Absolute::new, (Function<? super Absolute, ? extends Integer>)Absolute::y).codec();
        }
    }
    
    record BelowTop(int offset) implements VerticalAnchor {
        public static final Codec<BelowTop> CODEC;
        
        @Override
        public int resolveY(final WorldGenerationContext context) {
            return context.getGenDepth() - 1 + context.getMinGenY() - this.offset;
        }
        
        @Override
        public String toString() {
            return this.offset + " below top";
        }
        
        static {
            CODEC = Codec.intRange(-2032, 2031).fieldOf("below_top").xmap((Function<? super Integer, ? extends BelowTop>)BelowTop::new, (Function<? super BelowTop, ? extends Integer>)BelowTop::offset).codec();
        }
    }
}
