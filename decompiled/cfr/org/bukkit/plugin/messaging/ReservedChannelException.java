/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.messaging;

public class ReservedChannelException
extends RuntimeException {
    private static transient /* synthetic */ String CquRMVDpbX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ReservedChannelException() {
        this("Attempted to register for a reserved channel name.");
    }

    public ReservedChannelException(String name) {
        super("Attempted to register for a reserved channel name ('" + name + "')");
    }
}

