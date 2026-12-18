// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.ansi;

import java.util.function.Consumer;

final class Formats
{
    private Formats() {
    }
    
    static String reset() {
        return "0";
    }
    
    static String bold(final boolean active) {
        return active ? "1" : "22";
    }
    
    static String italics(final boolean active) {
        return active ? "3" : "23";
    }
    
    static String underlined(final boolean active) {
        return active ? "4" : "24";
    }
    
    static String strikethrough(final boolean active) {
        return active ? "9" : "29";
    }
    
    static String obfuscated(final boolean active) {
        return active ? "8" : "28";
    }
    
    static void emit(final String sequence, final StringBuilder buffer) {
        buffer.append("\u001b[").append(sequence).append('m');
    }
    
    static void emit(final Consumer<StringBuilder> sequence, final StringBuilder buffer) {
        buffer.append("\u001b[");
        sequence.accept(buffer);
        buffer.append("m");
    }
}
