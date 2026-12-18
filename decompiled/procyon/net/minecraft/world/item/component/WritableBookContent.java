// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.server.network.Filterable;
import java.util.List;

record WritableBookContent(List<Filterable<String>> pages) implements BookContent<String, WritableBookContent> {
    public static final WritableBookContent EMPTY;
    public static final int PAGE_EDIT_LENGTH = 1024;
    public static final int MAX_PAGES = 100;
    private static final Codec<Filterable<String>> PAGE_CODEC;
    public static final Codec<List<Filterable<String>>> PAGES_CODEC;
    public static final Codec<WritableBookContent> CODEC;
    public static final StreamCodec<ByteBuf, WritableBookContent> STREAM_CODEC;
    
    public WritableBookContent {
        if (pages.size() > 100) {
            throw new IllegalArgumentException("Got " + pages.size() + " pages, but maximum is 100");
        }
    }
    
    public Stream<String> getPages(final boolean filtered) {
        return this.pages.stream().map(page -> page.get(filtered));
    }
    
    @Override
    public WritableBookContent withReplacedPages(final List<Filterable<String>> newPages) {
        return new WritableBookContent(newPages);
    }
    
    static {
        EMPTY = new WritableBookContent(List.of());
        PAGE_CODEC = Filterable.codec(Codec.string(0, 1024));
        PAGES_CODEC = WritableBookContent.PAGE_CODEC.sizeLimitedListOf(100);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(WritableBookContent.PAGES_CODEC.optionalFieldOf("pages", List.of()).forGetter(WritableBookContent::pages)).apply(instance, WritableBookContent::new));
        STREAM_CODEC = Filterable.streamCodec(ByteBufCodecs.stringUtf8(1024)).apply(ByteBufCodecs.list(100)).map((Function<? super List<Filterable<String>>, ? extends WritableBookContent>)WritableBookContent::new, (Function<? super WritableBookContent, ? extends List<Filterable<String>>>)WritableBookContent::pages);
    }
}
