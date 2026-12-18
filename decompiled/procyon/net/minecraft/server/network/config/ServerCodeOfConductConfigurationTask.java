// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network.config;

import net.minecraft.network.protocol.configuration.ClientboundCodeOfConductPacket;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.server.network.ConfigurationTask;

public class ServerCodeOfConductConfigurationTask implements ConfigurationTask
{
    public static final Type TYPE;
    private final Supplier<String> codeOfConduct;
    
    public ServerCodeOfConductConfigurationTask(final Supplier<String> codeOfConduct) {
        this.codeOfConduct = codeOfConduct;
    }
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        task.accept(new ClientboundCodeOfConductPacket(this.codeOfConduct.get()));
    }
    
    @Override
    public Type type() {
        return ServerCodeOfConductConfigurationTask.TYPE;
    }
    
    static {
        TYPE = new Type("server_code_of_conduct");
    }
}
