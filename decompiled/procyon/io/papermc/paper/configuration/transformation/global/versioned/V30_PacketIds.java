// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.global.versioned;

import com.google.gson.JsonObject;
import java.util.Iterator;
import java.io.Reader;
import java.io.IOException;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedInputStream;
import com.google.common.collect.ImmutableMap;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import net.minecraft.resources.Identifier;
import java.util.Map;
import com.google.gson.Gson;
import org.spongepowered.configurate.transformation.TransformAction;

public class V30_PacketIds implements TransformAction
{
    public static final V30_PacketIds INSTANCE;
    private static final int VERSION = 30;
    private static final Gson GSON;
    private static final Map<String, Identifier> MOJANG_TO_ID;
    
    public static void apply(final ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(30, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "packet-limiter", "overrides", ConfigurationTransformation.WILDCARD_OBJECT }), (TransformAction)V30_PacketIds.INSTANCE).build());
    }
    
    private V30_PacketIds() {
    }
    
    public Object[] visitPath(final NodePath path, final ConfigurationNode value) {
        final String oldClassName = path.get(path.size() - 1).toString();
        if (V30_PacketIds.MOJANG_TO_ID.containsKey(oldClassName)) {
            return path.with(path.size() - 1, (Object)V30_PacketIds.MOJANG_TO_ID.get(oldClassName).toString()).array();
        }
        return null;
    }
    
    static {
        INSTANCE = new V30_PacketIds();
        GSON = new Gson();
        final ImmutableMap.Builder<String, Identifier> builder2 = ImmutableMap.builder();
        final InputStream input = V30_PacketIds.class.getResourceAsStream("/config-data/packet-limiter-upgrade-data.json");
        if (input == null) {
            throw new RuntimeException("Failed to load packet limiter upgrade data");
        }
        try (final Reader reader = new InputStreamReader(new BufferedInputStream(input))) {
            final JsonArray array = V30_PacketIds.GSON.fromJson(reader, JsonArray.class);
            for (final JsonElement element : array) {
                final JsonObject obj = element.getAsJsonObject();
                builder2.put(obj.get("simple_class_name").getAsString(), Identifier.parse(obj.get("id").getAsString()));
            }
        }
        catch (final IOException e) {
            throw new RuntimeException("Failed to load packet limiter upgrade data", e);
        }
        MOJANG_TO_ID = builder2.build();
    }
}
