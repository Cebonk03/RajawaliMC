// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.global.versioned;

import net.minecraft.server.dedicated.DedicatedServerProperties;
import org.spongepowered.configurate.ConfigurateException;
import net.minecraft.core.RegistryAccess;
import java.util.Properties;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;

public class V31_AllowNetherPropertiesToConfig implements ConfigurationTransformation
{
    public static final V31_AllowNetherPropertiesToConfig INSTANCE;
    private static final int VERSION = 31;
    
    public static void apply(final ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(31, (ConfigurationTransformation)V31_AllowNetherPropertiesToConfig.INSTANCE);
    }
    
    public void apply(final ConfigurationNode root) throws ConfigurateException {
        final DedicatedServer server = (DedicatedServer)MinecraftServer.getServer();
        final String raw = server.settings.getProperties().properties.getProperty("allow-nether");
        if (raw != null) {
            final ConfigurationNode node = root.node(new Object[] { "misc", "enable-nether" });
            node.set((Object)raw.equals("true"));
            server.settings.update(config -> {
                final Properties newProps = new Properties(config.properties);
                newProps.remove("allow-nether");
                return config.reload(server.registryAccess(), newProps, server.options);
            });
        }
    }
    
    static {
        INSTANCE = new V31_AllowNetherPropertiesToConfig();
    }
}
