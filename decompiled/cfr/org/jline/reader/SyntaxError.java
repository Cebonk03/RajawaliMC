/*
 * Decompiled with CFR 0.152.
 */
package org.jline.reader;

public class SyntaxError
extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int line;
    private final int column;
    private static transient /* synthetic */ String unkyfzOhUE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SyntaxError(int line, int column, String message) {
        super(message);
        this.line = line;
        this.column = column;
    }

    public int column() {
        return this.column;
    }

    public int line() {
        return this.line;
    }
}

