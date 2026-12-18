/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util;

public final class Patterns {
    public static final String COMMA_SEPARATOR = Patterns.toWhitespaceSeparator(",");
    public static final String COMMA_SPACE_SEPARATOR = Patterns.toWhitespaceSeparator("[,\\s]");
    public static final String WHITESPACE = "\\s*";
    private static transient /* synthetic */ String gXDpDTmNAJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Patterns() {
    }

    public static String toWhitespaceSeparator(String separator) {
        return WHITESPACE + separator + WHITESPACE;
    }
}

