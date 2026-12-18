/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import java.util.function.Predicate;
import org.bukkit.plugin.Plugin;

final class LifecycleEventRunner$$Lambda
implements Predicate {
    private final Plugin arg$1;
    private static transient /* synthetic */ String HcmZJtTrCB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LifecycleEventRunner$$Lambda(Plugin plugin) {
        this.arg$1 = plugin;
    }

    public boolean test(Object object) {
        return LifecycleEventRunner.lambda$removeEventHandlersOwnedBy$3(this.arg$1, (AbstractLifecycleEventType.RegisteredHandler)object);
    }
}

