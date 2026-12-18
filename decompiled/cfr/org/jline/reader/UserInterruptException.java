/*
 * Decompiled with CFR 0.152.
 */
package org.jline.reader;

public class UserInterruptException
extends RuntimeException {
    private static final long serialVersionUID = 6172232572140736750L;
    private final String partialLine;
    private static transient /* synthetic */ String HmmTQYKgXI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UserInterruptException(String partialLine) {
        this.partialLine = partialLine;
    }

    public String getPartialLine() {
        return this.partialLine;
    }
}

