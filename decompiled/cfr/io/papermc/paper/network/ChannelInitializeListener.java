/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.network;

import io.netty.channel.Channel;
import org.checkerframework.checker.nullness.qual.NonNull;

@FunctionalInterface
public interface ChannelInitializeListener {
    public void afterInitChannel(@NonNull Channel var1);
}

