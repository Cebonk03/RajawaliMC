/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.parsing.packrat;

public record Atom<T>(String name) {
    private static transient /* synthetic */ String lgYbgJUpxb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String toString() {
        return "<" + this.name + ">";
    }

    public static <T> Atom<T> of(String name) {
        return new Atom<T>(name);
    }
}

