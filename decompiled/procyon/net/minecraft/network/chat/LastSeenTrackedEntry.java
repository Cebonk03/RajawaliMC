// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

record LastSeenTrackedEntry(MessageSignature signature, boolean pending) {
    public LastSeenTrackedEntry acknowledge() {
        return this.pending ? new LastSeenTrackedEntry(this.signature, false) : this;
    }
}
