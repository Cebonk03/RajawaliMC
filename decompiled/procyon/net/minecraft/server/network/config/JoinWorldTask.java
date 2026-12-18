// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network.config;

import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import net.minecraft.server.network.ConfigurationTask;

public class JoinWorldTask implements ConfigurationTask
{
    public static final Type TYPE;
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        task.accept(ClientboundFinishConfigurationPacket.INSTANCE);
    }
    
    @Override
    public Type type() {
        return JoinWorldTask.TYPE;
    }
    
    static {
        TYPE = new Type("join_world");
    }
}
