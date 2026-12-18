/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper;

import me.lucko.spark.paper.common.tick.AbstractTickHook;
import me.lucko.spark.paper.common.tick.TickHook;
import org.bukkit.event.Listener;

public class PaperTickHook
extends AbstractTickHook
implements TickHook,
Listener {
    private boolean open = false;
    private static transient /* synthetic */ String edkKRZChlz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void start() {
        this.open = true;
    }

    @Override
    public void close() {
        this.open = false;
    }

    @Override
    public void onTick() {
        if (this.open) {
            super.onTick();
        }
    }
}

