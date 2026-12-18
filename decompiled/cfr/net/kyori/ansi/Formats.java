/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.ansi;

import java.util.function.Consumer;

final class Formats {
    private static transient /* synthetic */ String pzKmVRzkwI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Formats() {
    }

    static String reset() {
        return "0";
    }

    static String bold(boolean active) {
        return active ? "1" : "22";
    }

    static String italics(boolean active) {
        return active ? "3" : "23";
    }

    static String underlined(boolean active) {
        return active ? "4" : "24";
    }

    static String strikethrough(boolean active) {
        return active ? "9" : "29";
    }

    static String obfuscated(boolean active) {
        return active ? "8" : "28";
    }

    static void emit(String sequence, StringBuilder buffer) {
        buffer.append("\u001b[").append(sequence).append('m');
    }

    static void emit(Consumer<StringBuilder> sequence, StringBuilder buffer) {
        buffer.append("\u001b[");
        sequence.accept(buffer);
        buffer.append("m");
    }
}

