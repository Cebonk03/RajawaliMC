// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import java.util.function.Function;
import java.net.URISyntaxException;
import java.util.Objects;
import com.mojang.serialization.DataResult;
import java.net.URI;
import com.mojang.serialization.Codec;

public class ReferenceUtil
{
    public static final Codec<URI> REFERENCE_CODEC;
    
    public static URI createLocalReference(final String reference) {
        return URI.create("#/components/schemas/" + reference);
    }
    
    static {
        REFERENCE_CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(new URI(string));
            }
            catch (final URISyntaxException var2) {
                final URISyntaxException obj;
                Objects.requireNonNull(obj);
                return DataResult.error(obj::getMessage);
            }
        }, (Function<? super URI, ?>)URI::toString);
    }
}
