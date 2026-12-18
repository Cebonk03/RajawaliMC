/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

public interface VerticalAnchor {
    public static final Codec<VerticalAnchor> CODEC = Codec.xor(Absolute.CODEC, Codec.xor(AboveBottom.CODEC, BelowTop.CODEC)).xmap(VerticalAnchor::merge, VerticalAnchor::split);
    public static final VerticalAnchor BOTTOM = VerticalAnchor.aboveBottom(0);
    public static final VerticalAnchor TOP = VerticalAnchor.belowTop(0);

    public static VerticalAnchor absolute(int value) {
        return new Absolute(value);
    }

    public static VerticalAnchor aboveBottom(int value) {
        return new AboveBottom(value);
    }

    public static VerticalAnchor belowTop(int value) {
        return new BelowTop(value);
    }

    public static VerticalAnchor bottom() {
        return BOTTOM;
    }

    public static VerticalAnchor top() {
        return TOP;
    }

    private static VerticalAnchor merge(Either<Absolute, Either<AboveBottom, BelowTop>> anchor) {
        return (VerticalAnchor)((Object)anchor.map(Function.identity(), Either::unwrap));
    }

    private static Either<Absolute, Either<AboveBottom, BelowTop>> split(VerticalAnchor anchor) {
        return anchor instanceof Absolute ? Either.left((Absolute)anchor) : Either.right(anchor instanceof AboveBottom ? Either.left((AboveBottom)anchor) : Either.right((BelowTop)anchor));
    }

    public int resolveY(WorldGenerationContext var1);

    public record Absolute(int y) implements VerticalAnchor
    {
        public static final Codec<Absolute> CODEC = ((MapCodec)Codec.intRange(-2032, 2031).fieldOf("absolute")).xmap(Absolute::new, Absolute::y).codec();
        private static transient /* synthetic */ String CRGfcrbofP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int resolveY(WorldGenerationContext context) {
            return this.y;
        }

        @Override
        public String toString() {
            return this.y + " absolute";
        }
    }

    public record AboveBottom(int offset) implements VerticalAnchor
    {
        public static final Codec<AboveBottom> CODEC = ((MapCodec)Codec.intRange(-2032, 2031).fieldOf("above_bottom")).xmap(AboveBottom::new, AboveBottom::offset).codec();
        private static transient /* synthetic */ String pGrEbltgZl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int resolveY(WorldGenerationContext context) {
            return context.getMinGenY() + this.offset;
        }

        @Override
        public String toString() {
            return this.offset + " above bottom";
        }
    }

    public record BelowTop(int offset) implements VerticalAnchor
    {
        public static final Codec<BelowTop> CODEC = ((MapCodec)Codec.intRange(-2032, 2031).fieldOf("below_top")).xmap(BelowTop::new, BelowTop::offset).codec();
        private static transient /* synthetic */ String pjvSINjKjH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int resolveY(WorldGenerationContext context) {
            return context.getGenDepth() - 1 + context.getMinGenY() - this.offset;
        }

        @Override
        public String toString() {
            return this.offset + " below top";
        }
    }
}

