// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Iterator;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.util.Map;
import java.util.HashMap;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import com.google.gson.stream.JsonWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import com.google.gson.FieldNamingStrategy;
import com.google.gson.internal.Excluder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.TypeAdapterFactory;

final class UnknownPropertiesTypeAdapterFactory implements TypeAdapterFactory
{
    private static final TypeAdapterFactory instance;
    
    private UnknownPropertiesTypeAdapterFactory() {
    }
    
    static TypeAdapterFactory get() {
        return UnknownPropertiesTypeAdapterFactory.instance;
    }
    
    @Nullable
    @Override
    public <T> TypeAdapter<T> create(final Gson gson, final TypeToken<T> typeToken) {
        if (!IUnknownPropertiesConsumer.class.isAssignableFrom(typeToken.getRawType())) {
            return null;
        }
        final Class<IUnknownPropertiesConsumer> rawType = (Class<IUnknownPropertiesConsumer>)typeToken.getRawType();
        final TypeAdapter<IUnknownPropertiesConsumer> delegateTypeAdapter = gson.getDelegateAdapter(this, (TypeToken<IUnknownPropertiesConsumer>)typeToken);
        final Excluder excluder = gson.excluder();
        final FieldNamingStrategy fieldNamingStrategy = gson.fieldNamingStrategy();
        final TypeAdapter<T> castTypeAdapter;
        final TypeAdapter<IUnknownPropertiesConsumer> unknownPropertiesTypeAdapter = (TypeAdapter<IUnknownPropertiesConsumer>)(castTypeAdapter = (TypeAdapter<T>)create(rawType, delegateTypeAdapter, excluder, fieldNamingStrategy));
        return castTypeAdapter;
    }
    
    static {
        instance = new UnknownPropertiesTypeAdapterFactory();
    }
    
    private static final class UnknownPropertiesTypeAdapter<T extends IUnknownPropertiesConsumer> extends TypeAdapter<T>
    {
        private final TypeAdapter<T> typeAdapter;
        private final Collection<String> propertyNames;
        
        private UnknownPropertiesTypeAdapter(final TypeAdapter<T> typeAdapter, final Collection<String> propertyNames) {
            this.typeAdapter = typeAdapter;
            this.propertyNames = propertyNames;
        }
        
        private static <T extends IUnknownPropertiesConsumer> TypeAdapter<T> create(final Class<? super T> clazz, final TypeAdapter<T> typeAdapter, final Excluder excluder, final FieldNamingStrategy fieldNamingStrategy) {
            final Collection<String> propertyNames = getPropertyNames(clazz, excluder, fieldNamingStrategy);
            return new UnknownPropertiesTypeAdapter<T>(typeAdapter, propertyNames);
        }
        
        private static Collection<String> getPropertyNames(final Class<?> clazz, final Excluder excluder, final FieldNamingStrategy fieldNamingStrategy) {
            final Collection<String> propertyNames = new ArrayList<String>();
            for (Class<?> i = clazz; i.getSuperclass() != null && i != Object.class; i = i.getSuperclass()) {
                for (final Field declaredField : i.getDeclaredFields()) {
                    if (!excluder.excludeField(declaredField, false)) {
                        final String propertyName = fieldNamingStrategy.translateName(declaredField);
                        propertyNames.add(propertyName);
                    }
                }
            }
            return propertyNames;
        }
        
        @Override
        public void write(final JsonWriter out, final T value) throws IOException {
            this.typeAdapter.write(out, value);
        }
        
        @Nullable
        @Override
        public T read(final JsonReader in) {
            final JsonParser parser = new JsonParser();
            final JsonElement jsonElement = parser.parse(in);
            if (jsonElement == null || jsonElement.isJsonNull()) {
                return null;
            }
            final JsonObject jsonObjectToParse = jsonElement.getAsJsonObject();
            final Map<String, Object> unknownProperties = new HashMap<String, Object>();
            for (final Map.Entry<String, JsonElement> e : jsonObjectToParse.entrySet()) {
                final String propertyName = e.getKey();
                if (!this.propertyNames.contains(propertyName)) {
                    unknownProperties.put(propertyName, e.getValue());
                }
            }
            final T object = this.typeAdapter.fromJsonTree(jsonObjectToParse);
            if (!unknownProperties.isEmpty()) {
                object.acceptUnknownProperties(unknownProperties);
            }
            return object;
        }
    }
}
