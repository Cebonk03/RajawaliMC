/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.minecraft;

public class InsecurePublicKeyException
extends RuntimeException {
    private static transient /* synthetic */ String JLTCkKXaRp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public InsecurePublicKeyException(String message) {
        super(message);
    }

    public static class InvalidException
    extends InsecurePublicKeyException {
        private static transient /* synthetic */ String sPRYlHtZqQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public InvalidException(String message) {
            super(message);
        }
    }

    public static class MissingException
    extends InsecurePublicKeyException {
        private static transient /* synthetic */ String ACmtdvRtuv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public MissingException(String message) {
            super(message);
        }
    }
}

