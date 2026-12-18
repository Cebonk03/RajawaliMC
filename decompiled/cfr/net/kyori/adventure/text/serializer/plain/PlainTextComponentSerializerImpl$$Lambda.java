/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.serializer.plain;

import net.kyori.adventure.text.flattener.FlattenerListener;

final class PlainTextComponentSerializerImpl$$Lambda
implements FlattenerListener {
    private final StringBuilder arg$1;
    private static transient /* synthetic */ String ZuQqBwMrzp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlainTextComponentSerializerImpl$$Lambda(StringBuilder stringBuilder) {
        this.arg$1 = stringBuilder;
    }

    @Override
    public void component(String string) {
        StringBuilder stringBuilder = this.arg$1.append(string);
    }
}

