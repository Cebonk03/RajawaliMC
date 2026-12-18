// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import net.minecraft.network.chat.Style;
import java.util.Optional;
import net.minecraft.network.chat.FormattedText;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.ComponentContents;

public interface PlainTextContents extends ComponentContents
{
    public static final MapCodec<PlainTextContents> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("text").forGetter(PlainTextContents::text)).apply(instance, PlainTextContents::create));
    public static final PlainTextContents EMPTY = new PlainTextContents() {
        @Override
        public String toString() {
            return "empty";
        }
        
        @Override
        public String text() {
            return "";
        }
    };
    
    default PlainTextContents create(final String text) {
        return text.isEmpty() ? PlainTextContents.EMPTY : new LiteralContents(text);
    }
    
    String text();
    
    default MapCodec<PlainTextContents> codec() {
        return PlainTextContents.MAP_CODEC;
    }
    
    record LiteralContents(String text) implements PlainTextContents {
        @Override
        public boolean equals(final Object obj) {
            if (this != obj) {
                if (obj instanceof final LiteralContents literalContents) {
                    if (this.text.equals(literalContents.text)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            return this.text.hashCode();
        }
        
        @Override
        public <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
            return contentConsumer.accept(this.text);
        }
        
        @Override
        public <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
            return styledContentConsumer.accept(style, this.text);
        }
        
        @Override
        public String toString() {
            return "literal{" + this.text;
        }
    }
}
