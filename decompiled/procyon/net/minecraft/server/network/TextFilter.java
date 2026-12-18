// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import java.util.function.Function;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TextFilter
{
    public static final TextFilter DUMMY = new TextFilter() {
        @Override
        public CompletableFuture<FilteredText> processStreamMessage(final String text) {
            return CompletableFuture.completedFuture(FilteredText.passThrough(text));
        }
        
        @Override
        public CompletableFuture<List<FilteredText>> processMessageBundle(final List<String> texts) {
            return CompletableFuture.completedFuture((List<FilteredText>)texts.stream().map((Function<? super Object, ?>)FilteredText::passThrough).collect((Collector<? super Object, ?, U>)ImmutableList.toImmutableList()));
        }
    };
    
    default void join() {
    }
    
    default void leave() {
    }
    
    CompletableFuture<FilteredText> processStreamMessage(final String p0);
    
    CompletableFuture<List<FilteredText>> processMessageBundle(final List<String> p0);
}
