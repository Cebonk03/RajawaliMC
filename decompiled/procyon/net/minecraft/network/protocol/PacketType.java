// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import net.minecraft.resources.Identifier;

record PacketType<T extends Packet<?>>(PacketFlow flow, Identifier id) {
    @Override
    public String toString() {
        return this.flow.id() + "/" + String.valueOf(this.id);
    }
}
