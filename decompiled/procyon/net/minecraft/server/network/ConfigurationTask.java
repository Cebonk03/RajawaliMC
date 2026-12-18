// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;

public interface ConfigurationTask
{
    void start(final Consumer<Packet<?>> p0);
    
    default boolean tick() {
        return false;
    }
    
    Type type();
    
    record Type(String id) {
        @Override
        public String toString() {
            return this.id;
        }
    }
}
