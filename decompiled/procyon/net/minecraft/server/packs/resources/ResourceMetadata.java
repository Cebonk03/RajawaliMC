// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.List;
import java.util.Collection;
import java.util.function.Function;
import java.util.Objects;
import java.io.IOException;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;

public interface ResourceMetadata
{
    public static final ResourceMetadata EMPTY = new ResourceMetadata() {
        @Override
        public <T> Optional<T> getSection(final MetadataSectionType<T> type) {
            return Optional.empty();
        }
    };
    public static final IoSupplier<ResourceMetadata> EMPTY_SUPPLIER = () -> ResourceMetadata.EMPTY;
    
    default ResourceMetadata fromJsonStream(final InputStream stream) throws IOException {
        ResourceMetadata var3;
        try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            final JsonObject jsonObject = GsonHelper.parse(bufferedReader);
            var3 = new ResourceMetadata() {
                @Override
                public <T> Optional<T> getSection(final MetadataSectionType<T> type) {
                    final String string = type.name();
                    if (jsonObject.has(string)) {
                        final T orThrow = type.codec().parse(JsonOps.INSTANCE, jsonObject.get(string)).getOrThrow(JsonParseException::new);
                        return Optional.of(orThrow);
                    }
                    return Optional.empty();
                }
            };
        }
        return var3;
    }
    
     <T> Optional<T> getSection(final MetadataSectionType<T> p0);
    
    default <T> Optional<MetadataSectionType.WithValue<T>> getTypedSection(final MetadataSectionType<T> type) {
        final Optional<Object> section = this.getSection((MetadataSectionType<Object>)type);
        Objects.requireNonNull(type);
        return (Optional<MetadataSectionType.WithValue<T>>)section.map((Function<? super Object, ?>)type::withValue);
    }
    
    default List<MetadataSectionType.WithValue<?>> getTypedSections(final Collection<MetadataSectionType<?>> types) {
        return types.stream().map((Function<? super MetadataSectionType<?>, ?>)this::getTypedSection).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, List<MetadataSectionType.WithValue<?>>>)Collectors.toUnmodifiableList());
    }
}
