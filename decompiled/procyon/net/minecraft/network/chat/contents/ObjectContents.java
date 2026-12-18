// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.contents.objects.ObjectInfos;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Style;
import java.util.Optional;
import net.minecraft.network.chat.FormattedText;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.network.chat.ComponentContents;

record ObjectContents(ObjectInfo contents) implements ComponentContents {
    private static final String PLACEHOLDER;
    public static final MapCodec<ObjectContents> MAP_CODEC;
    
    @Override
    public MapCodec<ObjectContents> codec() {
        return ObjectContents.MAP_CODEC;
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
        return contentConsumer.accept(this.contents.description());
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
        return styledContentConsumer.accept(style.withFont(this.contents.fontDescription()), ObjectContents.PLACEHOLDER);
    }
    
    static {
        PLACEHOLDER = Character.toString('\ufffc');
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ObjectInfos.CODEC.forGetter(ObjectContents::contents)).apply(instance, ObjectContents::new));
    }
}
