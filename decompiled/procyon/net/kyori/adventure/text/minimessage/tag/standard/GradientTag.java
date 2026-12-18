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
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import java.util.function.Consumer;
import net.kyori.adventure.util.RGBLike;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.format.TextColor;

class GradientTag extends AbstractColorChangingTag
{
    private static final String GRADIENT = "gradient";
    private static final TextColor DEFAULT_WHITE;
    private static final TextColor DEFAULT_BLACK;
    static final TagResolver RESOLVER;
    private int index;
    private double multiplier;
    private final TextColor[] colors;
    double phase;
    private final boolean negativePhase;
    
    static Tag create(final ArgumentQueue args, final Context ctx) {
        double phase = 0.0;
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
                            phase = possiblePhase.getAsDouble();
                            if (phase < -1.0 || phase > 1.0) {
                                throw ctx.newException(String.format("Gradient phase is out of range (%s). Must be in the range [-1.0, 1.0] (inclusive).", phase), args);
                            }
                            break;
                        }
                    }
                    throw ctx.newException(String.format("Unable to parse a color from '%s'. Please use named colors or hex (#RRGGBB) colors.", argValue), args);
                }
                textColors.add(color);
            }
            if (textColors.size() == 1) {
                throw ctx.newException("Invalid gradient, not enough colors. Gradients must have at least two colors.", args);
            }
        }
        else {
            textColors = Collections.emptyList();
        }
        return new GradientTag(phase, textColors, ctx);
    }
    
    GradientTag(final double phase, final List<TextColor> colors, final Context ctx) {
        super(ctx);
        this.index = 0;
        this.multiplier = 1.0;
        if (colors.isEmpty()) {
            this.colors = new TextColor[] { GradientTag.DEFAULT_WHITE, GradientTag.DEFAULT_BLACK };
        }
        else {
            this.colors = colors.toArray(new TextColor[0]);
        }
        if (phase < 0.0) {
            this.negativePhase = true;
            this.phase = 1.0 + phase;
            Collections.reverse(Arrays.asList(this.colors));
        }
        else {
            this.negativePhase = false;
            this.phase = phase;
        }
    }
    
    @Override
    protected void init() {
        this.multiplier = ((this.size() == 1) ? 0.0 : ((this.colors.length - 1) / (double)(this.size() - 1)));
        this.phase *= this.colors.length - 1;
        this.index = 0;
    }
    
    @Override
    protected void advanceColor() {
        ++this.index;
    }
    
    @Override
    protected TextColor color() {
        final double position = this.index * this.multiplier + this.phase;
        final int lowUnclamped = (int)Math.floor(position);
        final int high = (int)Math.ceil(position) % this.colors.length;
        final int low = lowUnclamped % this.colors.length;
        return TextColor.lerp((float)position - lowUnclamped, this.colors[low], this.colors[high]);
    }
    
    @NotNull
    @Override
    protected Consumer<TokenEmitter> preserveData() {
        TextColor[] colors;
        double phase;
        if (this.negativePhase) {
            colors = Arrays.copyOf(this.colors, this.colors.length);
            Collections.reverse(Arrays.asList(colors));
            phase = this.phase - 1.0;
        }
        else {
            colors = this.colors;
            phase = this.phase;
        }
        return emit -> {
            emit.tag("gradient");
            if (colors.length != 2 || !colors[0].equals(GradientTag.DEFAULT_WHITE) || !colors[1].equals(GradientTag.DEFAULT_BLACK)) {
                int i = 0;
                for (int length = colors.length; i < length; ++i) {
                    final TextColor color = colors[i];
                    if (color instanceof NamedTextColor) {
                        emit.argument(NamedTextColor.NAMES.keyOrThrow((NamedTextColor)color));
                    }
                    else {
                        emit.argument(color.asHexString());
                    }
                }
            }
            if (phase != 0.0) {
                emit.argument(Double.toString(phase));
            }
        };
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("phase", this.phase), ExaminableProperty.of("colors", (Object)this.colors) });
    }
    
    @Override
    public boolean equals(@Nullable final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final GradientTag that = (GradientTag)other;
        return this.index == that.index && this.phase == that.phase && Arrays.equals(this.colors, that.colors);
    }
    
    @Override
    public int hashCode() {
        int result = Objects.hash(this.index, this.phase);
        result = 31 * result + Arrays.hashCode(this.colors);
        return result;
    }
    
    static {
        DEFAULT_WHITE = TextColor.color(16777215);
        DEFAULT_BLACK = TextColor.color(0);
        RESOLVER = SerializableResolver.claimingComponent("gradient", GradientTag::create, AbstractColorChangingTag::claimComponent);
    }
}
