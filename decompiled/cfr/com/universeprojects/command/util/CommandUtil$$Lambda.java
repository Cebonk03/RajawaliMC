/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.util;

import com.universeprojects.command.util.CommandUtil;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;

final class CommandUtil$$Lambda
implements Supplier {
    private final Component arg$1;
    private static transient /* synthetic */ String lYcrdyOXxM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CommandUtil$$Lambda(Component component) {
        this.arg$1 = component;
    }

    public Object get() {
        return CommandUtil.lambda$sendMessage$0(this.arg$1);
    }
}

