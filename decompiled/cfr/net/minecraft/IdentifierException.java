/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft;

import org.apache.commons.lang3.StringEscapeUtils;

public class IdentifierException
extends RuntimeException {
    private static transient /* synthetic */ String PlYnyOFcID = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public IdentifierException(String message) {
        super(StringEscapeUtils.escapeJava(message));
    }

    public IdentifierException(String message, Throwable cause) {
        super(StringEscapeUtils.escapeJava(message), cause);
    }
}

