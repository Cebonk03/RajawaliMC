/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event;

import com.google.common.base.Preconditions;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.AbstractLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import java.util.function.BooleanSupplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class PaperLifecycleEventManager<O extends LifecycleEventOwner>
implements LifecycleEventManager<O> {
    private final O owner;
    public final BooleanSupplier registrationCheck;
    private static transient /* synthetic */ String FEVHavPkXc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperLifecycleEventManager(O owner, BooleanSupplier registrationCheck) {
        this.owner = owner;
        this.registrationCheck = registrationCheck;
    }

    @Override
    public void registerEventHandler(LifecycleEventHandlerConfiguration<? super O> handlerConfiguration) {
        Preconditions.checkState(this.registrationCheck.getAsBoolean(), "Cannot register lifecycle event handlers");
        ((AbstractLifecycleEventHandlerConfiguration)handlerConfiguration).registerFrom(this.owner);
    }
}

