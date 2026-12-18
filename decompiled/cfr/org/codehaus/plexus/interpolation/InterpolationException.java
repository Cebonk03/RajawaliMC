/*
 * Decompiled with CFR 0.152.
 */
package org.codehaus.plexus.interpolation;

public class InterpolationException
extends Exception {
    private static final long serialVersionUID = 1L;
    private final String expression;
    private static transient /* synthetic */ String xIqMLRHgAC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public InterpolationException(String message, String expression, Throwable cause) {
        super(InterpolationException.buildMessage(message, expression), cause);
        this.expression = expression;
    }

    public InterpolationException(String message, String expression) {
        super(InterpolationException.buildMessage(message, expression));
        this.expression = expression;
    }

    private static String buildMessage(String message, String expression) {
        return "Resolving expression: '" + expression + "': " + message;
    }

    public String getExpression() {
        return this.expression;
    }
}

