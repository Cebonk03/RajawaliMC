/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin;

public class AuthorNagException
extends RuntimeException {
    private final String message;
    private static transient /* synthetic */ String AtMMTGQLJB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AuthorNagException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

