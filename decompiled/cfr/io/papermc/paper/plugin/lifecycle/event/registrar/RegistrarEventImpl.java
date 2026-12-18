/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.registrar;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.OwnerAwareLifecycleEvent;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public class RegistrarEventImpl<R extends PaperRegistrar<? super O>, O extends LifecycleEventOwner>
implements PaperLifecycleEvent,
OwnerAwareLifecycleEvent<O>,
RegistrarEvent<R> {
    private final R registrar;
    private final Class<? extends O> ownerClass;
    private static transient /* synthetic */ String VKfwuTLopN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RegistrarEventImpl(R registrar, Class<? extends O> ownerClass) {
        this.registrar = registrar;
        this.ownerClass = ownerClass;
    }

    @Override
    public R registrar() {
        return this.registrar;
    }

    @Override
    public final void setOwner(@Nullable O owner) {
        this.registrar.setCurrentContext(owner);
    }

    @Override
    public final @Nullable O castOwner(LifecycleEventOwner owner) {
        return (O)(this.ownerClass.isInstance(owner) ? (LifecycleEventOwner)this.ownerClass.cast(owner) : null);
    }

    @Override
    public void invalidate() {
        this.registrar.invalidate();
    }

    public String toString() {
        return "RegistrarEventImpl{registrar=" + String.valueOf(this.registrar) + ", ownerClass=" + String.valueOf(this.ownerClass) + "}";
    }

    public static class ReloadableImpl<R extends PaperRegistrar<? super O>, O extends LifecycleEventOwner>
    extends RegistrarEventImpl<R, O>
    implements ReloadableRegistrarEvent<R> {
        private final ReloadableRegistrarEvent.Cause cause;
        private static transient /* synthetic */ String RRlrKXFDvk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ReloadableImpl(R registrar, Class<? extends O> ownerClass, ReloadableRegistrarEvent.Cause cause) {
            super(registrar, ownerClass);
            this.cause = cause;
        }

        @Override
        public ReloadableRegistrarEvent.Cause cause() {
            return this.cause;
        }

        @Override
        public String toString() {
            return "ReloadableImpl{cause=" + String.valueOf((Object)this.cause) + "} " + super.toString();
        }
    }
}

