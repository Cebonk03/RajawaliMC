/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.log;

import java.util.logging.LogManager;

public class CustomLogManager
extends LogManager {
    private static CustomLogManager instance;
    private static transient /* synthetic */ String UIdReyMlLA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CustomLogManager() {
        instance = this;
    }

    @Override
    public void reset() {
    }

    private void superReset() {
        super.reset();
    }

    public static void forceReset() {
        if (instance != null) {
            instance.superReset();
        }
    }
}

