/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper;

import me.lucko.spark.paper.common.tick.AbstractTickReporter;
import me.lucko.spark.paper.common.tick.TickReporter;
import org.bukkit.event.Listener;

public class PaperTickReporter
extends AbstractTickReporter
implements TickReporter,
Listener {
    private boolean open = false;
    private static transient /* synthetic */ String TWnhXdNTiN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void start() {
        this.open = true;
    }

    @Override
    public void close() {
        this.open = false;
    }

    @Override
    public void onTick(double duration) {
        if (this.open) {
            super.onTick(duration);
        }
    }
}

