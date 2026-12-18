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
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.TransformAction;

public class V29_LogIPs implements TransformAction
{
    private static final int VERSION = 29;
    private static final NodePath PATH;
    private static final V29_LogIPs INSTANCE;
    
    private V29_LogIPs() {
    }
    
    public static void apply(final ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(29, ConfigurationTransformation.builder().addAction(V29_LogIPs.PATH, (TransformAction)V29_LogIPs.INSTANCE).build());
    }
    
    public Object[] visitPath(final NodePath path, final ConfigurationNode value) throws ConfigurateException {
        final DedicatedServer server = (DedicatedServer)MinecraftServer.getServer();
        final boolean val = value.getBoolean(server.settings.getProperties().logIPs);
        server.settings.update(config -> {
            final Properties newProps = new Properties(config.properties);
            newProps.setProperty("log-ips", String.valueOf(val));
            return config.reload(server.registryAccess(), newProps, server.options);
        });
        value.raw((Object)null);
        return null;
    }
    
    static {
        PATH = NodePath.path(new Object[] { "logging", "log-player-ip-addresses" });
        INSTANCE = new V29_LogIPs();
    }
}
