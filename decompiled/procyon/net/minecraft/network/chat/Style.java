// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import java.util.Objects;
import java.util.Optional;

public final class Style
{
    public static final Style EMPTY;
    public static final int NO_SHADOW = 0;
    final TextColor color;
    final Integer shadowColor;
    final Boolean bold;
    final Boolean italic;
    final Boolean underlined;
    final Boolean strikethrough;
    final Boolean obfuscated;
    final ClickEvent clickEvent;
    final HoverEvent hoverEvent;
    final String insertion;
    final FontDescription font;
    
    private static Style create(final Optional<TextColor> color, final Optional<Integer> shadowColor, final Optional<Boolean> bold, final Optional<Boolean> italic, final Optional<Boolean> underlined, final Optional<Boolean> strikethrough, final Optional<Boolean> obfuscated, final Optional<ClickEvent> clickEvent, final Optional<HoverEvent> hoverEvent, final Optional<String> insertion, final Optional<FontDescription> font) {
        final Style style = new Style(color.orElse(null), shadowColor.orElse(null), bold.orElse(null), italic.orElse(null), underlined.orElse(null), strikethrough.orElse(null), obfuscated.orElse(null), clickEvent.orElse(null), hoverEvent.orElse(null), insertion.orElse(null), font.orElse(null));
        return style.equals(Style.EMPTY) ? Style.EMPTY : style;
    }
    
    private Style(final TextColor color, final Integer shadowColor, final Boolean bold, final Boolean italic, final Boolean underlined, final Boolean strikethrough, final Boolean obfuscated, final ClickEvent clickEvent, final HoverEvent hoverEvent, final String insertion, final FontDescription font) {
        this.color = color;
        this.shadowColor = shadowColor;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
        this.font = font;
    }
    
    public TextColor getColor() {
        return this.color;
    }
    
    public Integer getShadowColor() {
        return this.shadowColor;
    }
    
    public boolean isBold() {
        return this.bold == Boolean.TRUE;
    }
    
    public boolean isItalic() {
        return this.italic == Boolean.TRUE;
    }
    
    public boolean isStrikethrough() {
        return this.strikethrough == Boolean.TRUE;
    }
    
    public boolean isUnderlined() {
        return this.underlined == Boolean.TRUE;
    }
    
    public boolean isObfuscated() {
        return this.obfuscated == Boolean.TRUE;
    }
    
    public boolean isEmpty() {
        return this == Style.EMPTY;
    }
    
    public ClickEvent getClickEvent() {
        return this.clickEvent;
    }
    
    public HoverEvent getHoverEvent() {
        return this.hoverEvent;
    }
    
    public String getInsertion() {
        return this.insertion;
    }
    
    public FontDescription getFont() {
        return (this.font != null) ? this.font : FontDescription.DEFAULT;
    }
    
    private static <T> Style checkEmptyAfterChange(final Style style, final T oldValue, final T newValue) {
        return (oldValue != null && newValue == null && style.equals(Style.EMPTY)) ? Style.EMPTY : style;
    }
    
    public Style withColor(final TextColor color) {
        return Objects.equals(this.color, color) ? this : checkEmptyAfterChange(new Style(color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.color, color);
    }
    
    public Style withColor(final ChatFormatting formatting) {
        return this.withColor((formatting != null) ? TextColor.fromLegacyFormat(formatting) : null);
    }
    
    public Style withColor(final int color) {
        return this.withColor(TextColor.fromRgb(color));
    }
    
    public Style withShadowColor(final int color) {
        return Objects.equals(this.shadowColor, color) ? this : checkEmptyAfterChange(new Style(this.color, color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.shadowColor, color);
    }
    
    public Style withoutShadow() {
        return this.withShadowColor(0);
    }
    
    public Style withBold(final Boolean bold) {
        return Objects.equals(this.bold, bold) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.bold, bold);
    }
    
    public Style withItalic(final Boolean italic) {
        return Objects.equals(this.italic, italic) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.italic, italic);
    }
    
    public Style withUnderlined(final Boolean underlined) {
        return Objects.equals(this.underlined, underlined) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.underlined, underlined);
    }
    
    public Style withStrikethrough(final Boolean strikethrough) {
        return Objects.equals(this.strikethrough, strikethrough) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.strikethrough, strikethrough);
    }
    
    public Style withObfuscated(final Boolean obfuscated) {
        return Objects.equals(this.obfuscated, obfuscated) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font), this.obfuscated, obfuscated);
    }
    
    public Style withClickEvent(final ClickEvent clickEvent) {
        return Objects.equals(this.clickEvent, clickEvent) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, clickEvent, this.hoverEvent, this.insertion, this.font), this.clickEvent, clickEvent);
    }
    
    public Style withHoverEvent(final HoverEvent hoverEvent) {
        return Objects.equals(this.hoverEvent, hoverEvent) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, hoverEvent, this.insertion, this.font), this.hoverEvent, hoverEvent);
    }
    
    public Style withInsertion(final String insertion) {
        return Objects.equals(this.insertion, insertion) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, insertion, this.font), this.insertion, insertion);
    }
    
    public Style withFont(final FontDescription font) {
        return Objects.equals(this.font, font) ? this : checkEmptyAfterChange(new Style(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, font), this.font, font);
    }
    
    public Style applyFormat(final ChatFormatting formatting) {
        TextColor textColor = this.color;
        Boolean _boolean = this.bold;
        Boolean _boolean2 = this.italic;
        Boolean _boolean3 = this.strikethrough;
        Boolean _boolean4 = this.underlined;
        Boolean _boolean5 = this.obfuscated;
        switch (formatting) {
            case OBFUSCATED: {
                _boolean5 = true;
                break;
            }
            case BOLD: {
                _boolean = true;
                break;
            }
            case STRIKETHROUGH: {
                _boolean3 = true;
                break;
            }
            case UNDERLINE: {
                _boolean4 = true;
                break;
            }
            case ITALIC: {
                _boolean2 = true;
                break;
            }
            case RESET: {
                return Style.EMPTY;
            }
            default: {
                textColor = TextColor.fromLegacyFormat(formatting);
                break;
            }
        }
        return new Style(textColor, this.shadowColor, _boolean, _boolean2, _boolean4, _boolean3, _boolean5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }
    
    public Style applyLegacyFormat(final ChatFormatting formatting) {
        TextColor textColor = this.color;
        Boolean _boolean = this.bold;
        Boolean _boolean2 = this.italic;
        Boolean _boolean3 = this.strikethrough;
        Boolean _boolean4 = this.underlined;
        Boolean _boolean5 = this.obfuscated;
        switch (formatting) {
            case OBFUSCATED: {
                _boolean5 = true;
                break;
            }
            case BOLD: {
                _boolean = true;
                break;
            }
            case STRIKETHROUGH: {
                _boolean3 = true;
                break;
            }
            case UNDERLINE: {
                _boolean4 = true;
                break;
            }
            case ITALIC: {
                _boolean2 = true;
                break;
            }
            case RESET: {
                return Style.EMPTY;
            }
            default: {
                _boolean5 = false;
                _boolean = false;
                _boolean3 = false;
                _boolean4 = false;
                _boolean2 = false;
                textColor = TextColor.fromLegacyFormat(formatting);
                break;
            }
        }
        return new Style(textColor, this.shadowColor, _boolean, _boolean2, _boolean4, _boolean3, _boolean5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }
    
    public Style applyFormats(final ChatFormatting... formats) {
        TextColor textColor = this.color;
        Boolean _boolean = this.bold;
        Boolean _boolean2 = this.italic;
        Boolean _boolean3 = this.strikethrough;
        Boolean _boolean4 = this.underlined;
        Boolean _boolean5 = this.obfuscated;
        for (final ChatFormatting chatFormatting : formats) {
            switch (chatFormatting) {
                case OBFUSCATED: {
                    _boolean5 = true;
                    break;
                }
                case BOLD: {
                    _boolean = true;
                    break;
                }
                case STRIKETHROUGH: {
                    _boolean3 = true;
                    break;
                }
                case UNDERLINE: {
                    _boolean4 = true;
                    break;
                }
                case ITALIC: {
                    _boolean2 = true;
                    break;
                }
                case RESET: {
                    return Style.EMPTY;
                }
                default: {
                    textColor = TextColor.fromLegacyFormat(chatFormatting);
                    break;
                }
            }
        }
        return new Style(textColor, this.shadowColor, _boolean, _boolean2, _boolean4, _boolean3, _boolean5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }
    
    public Style applyTo(final Style style) {
        if (this == Style.EMPTY) {
            return style;
        }
        return (style == Style.EMPTY) ? this : new Style((this.color != null) ? this.color : style.color, (this.shadowColor != null) ? this.shadowColor : style.shadowColor, (this.bold != null) ? this.bold : style.bold, (this.italic != null) ? this.italic : style.italic, (this.underlined != null) ? this.underlined : style.underlined, (this.strikethrough != null) ? this.strikethrough : style.strikethrough, (this.obfuscated != null) ? this.obfuscated : style.obfuscated, (this.clickEvent != null) ? this.clickEvent : style.clickEvent, (this.hoverEvent != null) ? this.hoverEvent : style.hoverEvent, (this.insertion != null) ? this.insertion : style.insertion, (this.font != null) ? this.font : style.font);
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder("{");
        class Collector
        {
            private boolean isNotFirst;
            
            Collector(final Style this$0) {
            }
            
            private void prependSeparator() {
                if (this.isNotFirst) {
                    stringBuilder.append(',');
                }
                this.isNotFirst = true;
            }
            
            void addFlagString(final String key, final Boolean value) {
                if (value != null) {
                    this.prependSeparator();
                    if (!value) {
                        stringBuilder.append('!');
                    }
                    stringBuilder.append(key);
                }
            }
            
            void addValueString(final String key, final Object value) {
                if (value != null) {
                    this.prependSeparator();
                    stringBuilder.append(key);
                    stringBuilder.append('=');
                    stringBuilder.append(value);
                }
            }
        }
        final Collector collector = new Collector(this);
        collector.addValueString("color", this.color);
        collector.addValueString("shadowColor", this.shadowColor);
        collector.addFlagString("bold", this.bold);
        collector.addFlagString("italic", this.italic);
        collector.addFlagString("underlined", this.underlined);
        collector.addFlagString("strikethrough", this.strikethrough);
        collector.addFlagString("obfuscated", this.obfuscated);
        collector.addValueString("clickEvent", this.clickEvent);
        collector.addValueString("hoverEvent", this.hoverEvent);
        collector.addValueString("insertion", this.insertion);
        collector.addValueString("font", this.font);
        stringBuilder.append("}");
        return stringBuilder.toString();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final Style style) {
                if (this.bold == style.bold && Objects.equals(this.getColor(), style.getColor()) && Objects.equals(this.getShadowColor(), style.getShadowColor()) && this.italic == style.italic && this.obfuscated == style.obfuscated && this.strikethrough == style.strikethrough && this.underlined == style.underlined && Objects.equals(this.clickEvent, style.clickEvent) && Objects.equals(this.hoverEvent, style.hoverEvent) && Objects.equals(this.insertion, style.insertion) && Objects.equals(this.font, style.font)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion);
    }
    
    static {
        EMPTY = new Style(null, null, null, null, null, null, null, null, null, null, null);
    }
    
    public static class Serializer
    {
        public static final MapCodec<Style> MAP_CODEC;
        public static final Codec<Style> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Style> TRUSTED_STREAM_CODEC;
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TextColor.CODEC.optionalFieldOf("color").forGetter(serializer -> Optional.ofNullable(serializer.color)), ExtraCodecs.ARGB_COLOR_CODEC.optionalFieldOf("shadow_color").forGetter(serializer -> Optional.ofNullable(serializer.shadowColor)), Codec.BOOL.optionalFieldOf("bold").forGetter(serializer -> Optional.ofNullable(serializer.bold)), Codec.BOOL.optionalFieldOf("italic").forGetter(serializer -> Optional.ofNullable(serializer.italic)), Codec.BOOL.optionalFieldOf("underlined").forGetter(serializer -> Optional.ofNullable(serializer.underlined)), Codec.BOOL.optionalFieldOf("strikethrough").forGetter(serializer -> Optional.ofNullable(serializer.strikethrough)), Codec.BOOL.optionalFieldOf("obfuscated").forGetter(serializer -> Optional.ofNullable(serializer.obfuscated)), ClickEvent.CODEC.optionalFieldOf("click_event").forGetter(serializer -> Optional.ofNullable(serializer.clickEvent)), HoverEvent.CODEC.optionalFieldOf("hover_event").forGetter(serializer -> Optional.ofNullable(serializer.hoverEvent)), Codec.STRING.optionalFieldOf("insertion").forGetter(serializer -> Optional.ofNullable(serializer.insertion)), FontDescription.CODEC.optionalFieldOf("font").forGetter(serializer -> Optional.ofNullable(serializer.font))).apply(instance, Style::create));
            CODEC = Serializer.MAP_CODEC.codec();
            TRUSTED_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(Serializer.CODEC);
        }
    }
}
