/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.ansi;

final class SystemConsole {
    private static transient /* synthetic */ String GyjRwvEwbT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SystemConsole() {
    }

    static boolean isTerminal() {
        return System.console() != null;
    }
}

