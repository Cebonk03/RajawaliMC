// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.GsonHelper;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import net.minecraft.server.packs.resources.IoSupplier;
import java.io.InputStream;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import org.slf4j.Logger;

public abstract class AbstractPackResources implements PackResources
{
    private static final Logger LOGGER;
    private final PackLocationInfo location;
    
    protected AbstractPackResources(final PackLocationInfo location) {
        this.location = location;
    }
    
    @Override
    public <T> T getMetadataSection(final MetadataSectionType<T> type) throws IOException {
        final IoSupplier<InputStream> rootResource = this.getRootResource("pack.mcmeta");
        if (rootResource == null) {
            return null;
        }
        Object var4;
        try (final InputStream inputStream = rootResource.get()) {
            var4 = getMetadataFromStream(type, inputStream, this.location);
        }
        return (T)var4;
    }
    
    public static <T> T getMetadataFromStream(final MetadataSectionType<T> type, final InputStream stream, final PackLocationInfo location) {
        JsonObject jsonObject;
        try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            jsonObject = GsonHelper.parse(bufferedReader);
        }
        catch (final Exception var9) {
            AbstractPackResources.LOGGER.error("Couldn't load {} {} metadata: {}", location.id(), type.name(), var9.getMessage());
            return null;
        }
        return jsonObject.has(type.name()) ? type.codec().parse(JsonOps.INSTANCE, jsonObject.get(type.name())).ifError(error -> AbstractPackResources.LOGGER.error("Couldn't load {} {} metadata: {}", location.id(), type.name(), error.message())).result().orElse(null) : null;
    }
    
    @Override
    public PackLocationInfo location() {
        return this.location;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
