// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.Objects;
import java.util.Arrays;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import net.kyori.adventure.util.RGBLike;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import java.util.OptionalDouble;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.examination.Examinable;
import net.kyori.adventure.text.minimessage.tag.Inserting;

public final class TransitionTag implements Inserting, Examinable
{
    public static final String TRANSITION = "transition";
    private final TextColor[] colors;
    private final float phase;
    private final boolean negativePhase;
    static final TagResolver RESOLVER;
    
    static Tag create(final ArgumentQueue args, final Context ctx) {
        float phase = 0.0f;
        List<TextColor> textColors;
        if (args.hasNext()) {
            textColors = new ArrayList<TextColor>();
            while (args.hasNext()) {
                final Tag.Argument arg = args.pop();
                final String argValue = arg.value();
                final TextColor color = ColorTagResolver.resolveColorOrNull(argValue);
                if (color == null) {
                    if (!args.hasNext()) {
                        final OptionalDouble possiblePhase = arg.asDouble();
                        if (possiblePhase.isPresent()) {
                            phase = (float)possiblePhase.getAsDouble();
                            if (phase < -1.0f || phase > 1.0f) {
                                throw ctx.newException(String.format("Gradient phase is out of range (%s). Must be in the range [-1.0f, 1.0f] (inclusive).", phase), args);
                            }
                            break;
                        }
                    }
                    throw ctx.newException(String.format("Unable to parse a color from '%s'. Please use named colors or hex (#RRGGBB) colors.", argValue), args);
                }
                textColors.add(color);
            }
            if (textColors.size() < 2) {
                throw ctx.newException("Invalid transition, not enough colors. Transitions must have at least two colors.", args);
            }
        }
        else {
            textColors = Collections.emptyList();
        }
        return new TransitionTag(phase, textColors);
    }
    
    private TransitionTag(final float phase, final List<TextColor> colors) {
        if (phase < 0.0f) {
            this.negativePhase = true;
            this.phase = 1.0f + phase;
            Collections.reverse(colors);
        }
        else {
            this.negativePhase = false;
            this.phase = phase;
        }
        if (colors.isEmpty()) {
            this.colors = new TextColor[] { TextColor.color(16777215), TextColor.color(0) };
        }
        else {
            this.colors = colors.toArray(new TextColor[0]);
        }
    }
    
    @NotNull
    @Override
    public Component value() {
        return Component.text("", this.color());
    }
    
    private TextColor color() {
        final float steps = 1.0f / (this.colors.length - 1);
        int colorIndex = 1;
        while (colorIndex < this.colors.length) {
            final float val = colorIndex * steps;
            if (val >= this.phase) {
                final float factor = 1.0f + (this.phase - val) * (this.colors.length - 1);
                if (this.negativePhase) {
                    return TextColor.lerp(1.0f - factor, this.colors[colorIndex], this.colors[colorIndex - 1]);
                }
                return TextColor.lerp(factor, this.colors[colorIndex - 1], this.colors[colorIndex]);
            }
            else {
                ++colorIndex;
            }
        }
        return this.colors[0];
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("phase", this.phase), ExaminableProperty.of("colors", (Object)this.colors) });
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final TransitionTag that = (TransitionTag)other;
        return this.phase == that.phase && Arrays.equals(this.colors, that.colors);
    }
    
    @Override
    public int hashCode() {
        int result = Objects.hash(this.phase);
        result = 31 * result + Arrays.hashCode(this.colors);
        return result;
    }
    
    static {
        RESOLVER = TagResolver.resolver("transition", TransitionTag::create);
    }
}
