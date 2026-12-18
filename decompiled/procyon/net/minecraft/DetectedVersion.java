// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.UUID;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.io.IOException;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonObject;
import java.util.Date;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.world.level.storage.DataVersion;
import org.slf4j.Logger;

public class DetectedVersion
{
    private static final Logger LOGGER;
    public static final WorldVersion BUILT_IN;
    
    public static WorldVersion createBuiltIn(final String id, final String name) {
        return createBuiltIn(id, name, true);
    }
    
    public static WorldVersion createBuiltIn(final String id, final String name, final boolean stable) {
        return new WorldVersion.Simple(id, name, new DataVersion(4671, "main"), SharedConstants.getProtocolVersion(), PackFormat.of(75, 0), PackFormat.of(94, 1), new Date(), stable);
    }
    
    private static WorldVersion createFromJson(final JsonObject json) {
        final JsonObject asJsonObject = GsonHelper.getAsJsonObject(json, "pack_version");
        return new WorldVersion.Simple(GsonHelper.getAsString(json, "id"), GsonHelper.getAsString(json, "name"), new DataVersion(GsonHelper.getAsInt(json, "world_version"), GsonHelper.getAsString(json, "series_id", "main")), GsonHelper.getAsInt(json, "protocol_version"), PackFormat.of(GsonHelper.getAsInt(asJsonObject, "resource_major"), GsonHelper.getAsInt(asJsonObject, "resource_minor")), PackFormat.of(GsonHelper.getAsInt(asJsonObject, "data_major"), GsonHelper.getAsInt(asJsonObject, "data_minor")), Date.from(ZonedDateTime.parse(GsonHelper.getAsString(json, "build_time")).toInstant()), GsonHelper.getAsBoolean(json, "stable"));
    }
    
    public static WorldVersion tryDetectVersion() {
        try {
            WorldVersion var2;
            try (final InputStream resourceAsStream = DetectedVersion.class.getResourceAsStream("/version.json")) {
                if (resourceAsStream == null) {
                    DetectedVersion.LOGGER.warn("Missing version information!");
                    final WorldVersion built_IN = DetectedVersion.BUILT_IN;
                    if (resourceAsStream != null) {
                        resourceAsStream.close();
                    }
                    return built_IN;
                }
                try (final InputStreamReader inputStreamReader = new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8)) {
                    var2 = createFromJson(GsonHelper.parse(inputStreamReader));
                }
            }
            return var2;
        }
        catch (final JsonParseException | IOException var3) {
            throw new IllegalStateException("Game version information is corrupt", var3);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        BUILT_IN = createBuiltIn(UUID.randomUUID().toString().replaceAll("-", ""), "Development Version");
    }
}
