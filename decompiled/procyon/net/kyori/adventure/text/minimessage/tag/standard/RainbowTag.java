// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import java.util.function.Consumer;
import net.kyori.adventure.util.HSVLike;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

final class RainbowTag extends AbstractColorChangingTag
{
    private static final String REVERSE = "!";
    private static final String RAINBOW = "rainbow";
    static final TagResolver RESOLVER;
    private final boolean reversed;
    private final double dividedPhase;
    private int colorIndex;
    
    static Tag create(final ArgumentQueue args, final Context ctx) {
        boolean reversed = false;
        int phase = 0;
        if (args.hasNext()) {
            String value = args.pop().value();
            if (value.startsWith("!")) {
                reversed = true;
                value = value.substring("!".length());
            }
            if (value.length() > 0) {
                try {
                    phase = Integer.parseInt(value);
                }
                catch (final NumberFormatException ex) {
                    throw ctx.newException("Expected phase, got " + value);
                }
            }
        }
        return new RainbowTag(reversed, phase, ctx);
    }
    
    private RainbowTag(final boolean reversed, final int phase, final Context ctx) {
        super(ctx);
        this.colorIndex = 0;
        this.reversed = reversed;
        this.dividedPhase = phase / 10.0;
    }
    
    @Override
    protected void init() {
        if (this.reversed) {
            this.colorIndex = this.size() - 1;
        }
    }
    
    @Override
    protected void advanceColor() {
        if (this.reversed) {
            if (this.colorIndex == 0) {
                this.colorIndex = this.size() - 1;
            }
            else {
                --this.colorIndex;
            }
        }
        else {
            ++this.colorIndex;
        }
    }
    
    @Override
    protected TextColor color() {
        final float index = (float)this.colorIndex;
        final float hue = (float)((index / this.size() + this.dividedPhase) % 1.0);
        return TextColor.color(HSVLike.hsvLike(hue, 1.0f, 1.0f));
    }
    
    @NotNull
    @Override
    protected Consumer<TokenEmitter> preserveData() {
        final boolean reversed = this.reversed;
        final int phase = (int)Math.round(this.dividedPhase * 10.0);
        return emit -> {
            emit.tag("rainbow");
            if (reversed && phase != 0) {
                emit.argument("!" + phase);
            }
            else if (reversed) {
                emit.argument("!");
            }
            else if (phase != 0) {
                emit.argument(Integer.toString(phase));
            }
        };
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of(ExaminableProperty.of("phase", this.dividedPhase));
    }
    
    @Override
    public boolean equals(@Nullable final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final RainbowTag that = (RainbowTag)other;
        return this.colorIndex == that.colorIndex && this.dividedPhase == that.dividedPhase;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.colorIndex, this.dividedPhase);
    }
    
    static {
        RESOLVER = SerializableResolver.claimingComponent("rainbow", RainbowTag::create, AbstractColorChangingTag::claimComponent);
    }
}
