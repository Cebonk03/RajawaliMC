// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import org.objectweb.asm.Type;

record RerouteReturn(Type type) {
    public int instruction() {
        return this.type.getOpcode(172);
    }
}
