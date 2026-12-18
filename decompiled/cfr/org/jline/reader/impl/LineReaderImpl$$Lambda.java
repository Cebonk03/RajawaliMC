/*
 * Decompiled with CFR 0.152.
 */
package org.jline.reader.impl;

import org.jline.reader.impl.LineReaderImpl;
import org.jline.terminal.Terminal;

final class LineReaderImpl$$Lambda
implements Terminal.SignalHandler {
    private final LineReaderImpl arg$1;
    private static transient /* synthetic */ String NBaiSLFxOW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LineReaderImpl$$Lambda(LineReaderImpl lineReaderImpl) {
        this.arg$1 = lineReaderImpl;
    }

    @Override
    public void handle(Terminal.Signal signal) {
        this.arg$1.handleSignal(signal);
    }
}

