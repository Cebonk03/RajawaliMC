/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.util;

import java.util.UUID;

public class UndashedUuid {
    private static transient /* synthetic */ String QFoxGRlVyg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static UUID fromString(String string) {
        if (string.indexOf(45) != -1) {
            throw new IllegalArgumentException("Invalid undashed UUID string: " + string);
        }
        return UndashedUuid.fromStringLenient(string);
    }

    public static UUID fromStringLenient(String string) {
        return UUID.fromString(string.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
    }

    public static String toString(UUID uuid) {
        return uuid.toString().replace("-", "");
    }
}

