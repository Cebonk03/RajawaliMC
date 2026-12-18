/*
 * Decompiled with CFR 0.152.
 */
package org.jline.terminal;

import java.util.function.Predicate;
import org.jline.terminal.TerminalBuilder;
import org.jline.terminal.spi.SystemStream;
import org.jline.terminal.spi.TerminalProvider;

final class TerminalBuilder$$Lambda
implements Predicate {
    private final SystemStream arg$1;
    private static transient /* synthetic */ String deFYiabdSK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TerminalBuilder$$Lambda(SystemStream systemStream) {
        this.arg$1 = systemStream;
    }

    public boolean test(Object object) {
        return TerminalBuilder.lambda$doBuild$4(this.arg$1, (TerminalProvider)object);
    }
}

