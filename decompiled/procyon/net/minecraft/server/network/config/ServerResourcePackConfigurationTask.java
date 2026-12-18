// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network.config;

import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import java.util.Optional;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConfigurationTask;

public class ServerResourcePackConfigurationTask implements ConfigurationTask
{
    public static final Type TYPE;
    private final MinecraftServer.ServerResourcePackInfo info;
    
    public ServerResourcePackConfigurationTask(final MinecraftServer.ServerResourcePackInfo info) {
        this.info = info;
    }
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        task.accept(new ClientboundResourcePackPushPacket(this.info.id(), this.info.url(), this.info.hash(), this.info.isRequired(), Optional.ofNullable(this.info.prompt())));
    }
    
    @Override
    public Type type() {
        return ServerResourcePackConfigurationTask.TYPE;
    }
    
    static {
        TYPE = new Type("server_resource_pack");
    }
}
