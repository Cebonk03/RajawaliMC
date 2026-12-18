/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.strategy;

import java.util.List;

public class PluginGraphCycleException
extends RuntimeException {
    private final List<List<String>> cycles;
    private static transient /* synthetic */ String mbYbhaJELm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PluginGraphCycleException(List<List<String>> cycles) {
        this.cycles = cycles;
    }

    public List<List<String>> getCycles() {
        return this.cycles;
    }
}

