/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.registrar;

import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface ReloadableRegistrarEvent<R extends Registrar>
extends RegistrarEvent<R> {
    @Contract(pure=true)
    public Cause cause();

    public static enum Cause {
        INITIAL,
        RELOAD;

    }
}

