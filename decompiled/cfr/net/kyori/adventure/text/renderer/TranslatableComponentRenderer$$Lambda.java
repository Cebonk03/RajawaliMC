/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.renderer;

import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.renderer.TranslatableComponentRenderer;

final class TranslatableComponentRenderer$$Lambda
implements Consumer {
    private final TranslatableComponentRenderer arg$1;
    private final ComponentBuilder arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String wtmIrhZJnT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TranslatableComponentRenderer$$Lambda(TranslatableComponentRenderer translatableComponentRenderer, ComponentBuilder componentBuilder, Object object) {
        this.arg$1 = translatableComponentRenderer;
        this.arg$2 = componentBuilder;
        this.arg$3 = object;
    }

    public void accept(Object object) {
        this.arg$1.lambda$optionallyRenderChildrenAppendAndBuild$1(this.arg$2, this.arg$3, (Component)object);
    }
}

