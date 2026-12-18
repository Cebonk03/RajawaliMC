/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives.compression;

import com.velocitypowered.natives.compression.JavaVelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;

final class JavaVelocityCompressor$$Lambda
implements VelocityCompressorFactory {
    private static transient /* synthetic */ String tvoSwmaLll = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JavaVelocityCompressor$$Lambda() {
    }

    @Override
    public VelocityCompressor create(int n) {
        return new JavaVelocityCompressor(n);
    }
}

