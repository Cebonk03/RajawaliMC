/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.network.FilteredText;

public interface TextFilter {
    public static final TextFilter DUMMY = new TextFilter(){
        private static transient /* synthetic */ String VYwEPIwSfy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public CompletableFuture<FilteredText> processStreamMessage(String text) {
            return CompletableFuture.completedFuture(FilteredText.passThrough(text));
        }

        @Override
        public CompletableFuture<List<FilteredText>> processMessageBundle(List<String> texts) {
            return CompletableFuture.completedFuture((List)texts.stream().map(FilteredText::passThrough).collect(ImmutableList.toImmutableList()));
        }
    };

    default public void join() {
    }

    default public void leave() {
    }

    public CompletableFuture<FilteredText> processStreamMessage(String var1);

    public CompletableFuture<List<FilteredText>> processMessageBundle(List<String> var1);
}

