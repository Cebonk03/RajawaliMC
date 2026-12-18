/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives.compression;

import com.velocitypowered.natives.compression.LibdeflateVelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;

final class LibdeflateVelocityCompressor$$Lambda
implements VelocityCompressorFactory {
    private static transient /* synthetic */ String WPituScdBM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LibdeflateVelocityCompressor$$Lambda() {
    }

    @Override
    public VelocityCompressor create(int n) {
        return new LibdeflateVelocityCompressor(n);
    }
}

