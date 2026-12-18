/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

public record ClientInfo(Integer connectionId) {
    private static transient /* synthetic */ String OgEyaMqYCw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ClientInfo of(Integer connectionId) {
        return new ClientInfo(connectionId);
    }
}

