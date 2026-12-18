/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.metadata;

import com.mojang.serialization.Codec;
import java.util.Optional;

public record MetadataSectionType<T>(String name, Codec<T> codec) {
    private static transient /* synthetic */ String RqyPDCNENB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public WithValue<T> withValue(T value) {
        return new WithValue<T>(this, value);
    }

    public record WithValue<T>(MetadataSectionType<T> type, T value) {
        private static transient /* synthetic */ String gtJNITZsUr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public <U> Optional<U> unwrapToType(MetadataSectionType<U> type) {
            return type == this.type ? Optional.of(this.value) : Optional.empty();
        }
    }
}

