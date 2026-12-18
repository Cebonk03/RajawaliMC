/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether;

public class RepositoryException
extends Exception {
    private static transient /* synthetic */ String djoKjaClUj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    protected static String getMessage(String prefix, Throwable cause) {
        String msg = "";
        if (cause != null) {
            msg = cause.getMessage();
            if (msg == null || msg.isEmpty()) {
                msg = cause.getClass().getSimpleName();
            }
            msg = prefix + msg;
        }
        return msg;
    }
}

