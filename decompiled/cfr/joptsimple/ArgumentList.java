/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

class ArgumentList {
    private final String[] arguments;
    private int currentIndex;
    private static transient /* synthetic */ String cnERwPxPGt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ArgumentList(String ... arguments) {
        this.arguments = (String[])arguments.clone();
    }

    boolean hasMore() {
        return this.currentIndex < this.arguments.length;
    }

    String next() {
        return this.arguments[this.currentIndex++];
    }

    String peek() {
        return this.arguments[this.currentIndex];
    }

    void treatNextAsLongOption() {
        if ('-' != this.arguments[this.currentIndex].charAt(0)) {
            this.arguments[this.currentIndex] = "--" + this.arguments[this.currentIndex];
        }
    }
}

