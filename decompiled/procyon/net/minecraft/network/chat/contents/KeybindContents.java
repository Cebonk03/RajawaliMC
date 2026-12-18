// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Style;
import java.util.Optional;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.ComponentContents;

public class KeybindContents implements ComponentContents
{
    public static final MapCodec<KeybindContents> MAP_CODEC;
    private final String name;
    private Supplier<Component> nameResolver;
    
    public KeybindContents(final String name) {
        this.name = name;
    }
    
    private Component getNestedComponent() {
        if (this.nameResolver == null) {
            this.nameResolver = KeybindResolver.keyResolver.apply(this.name);
        }
        return this.nameResolver.get();
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
        return this.getNestedComponent().visit(contentConsumer);
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
        return this.getNestedComponent().visit(styledContentConsumer, style);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final KeybindContents keybindContents) {
                if (this.name.equals(keybindContents.name)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.name.hashCode();
    }
    
    @Override
    public String toString() {
        return "keybind{" + this.name;
    }
    
    public String getName() {
        return this.name;
    }
    
    @Override
    public MapCodec<KeybindContents> codec() {
        return KeybindContents.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("keybind").forGetter(contents -> contents.name)).apply(instance, KeybindContents::new));
    }
}
