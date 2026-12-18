/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.transformation.global.versioned;

import java.util.Properties;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;

public class V29_LogIPs
implements TransformAction {
    private static final int VERSION = 29;
    private static final NodePath PATH = NodePath.path("logging", "log-player-ip-addresses");
    private static final V29_LogIPs INSTANCE = new V29_LogIPs();
    private static transient /* synthetic */ String tWRyQPzThF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V29_LogIPs() {
    }

    public static void apply(ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(29, ConfigurationTransformation.builder().addAction(PATH, INSTANCE).build());
    }

    @Override
    public Object @Nullable [] visitPath(NodePath path, ConfigurationNode value) throws ConfigurateException {
        DedicatedServer server = (DedicatedServer)MinecraftServer.getServer();
        boolean val = value.getBoolean(server.settings.getProperties().logIPs);
        server.settings.update(config -> {
            Properties newProps = new Properties(config.properties);
            newProps.setProperty("log-ips", String.valueOf(val));
            return config.reload(server.registryAccess(), newProps, server.options);
        });
        value.raw(null);
        return null;
    }
}

