// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.util;

import java.io.InputStream;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import io.netty.buffer.Unpooled;
import java.util.function.BooleanSupplier;

public class NativeConstraints
{
    private static final boolean NATIVES_ENABLED;
    private static final boolean IS_AMD64;
    private static final boolean IS_AARCH64;
    private static final boolean CAN_GET_MEMORYADDRESS;
    private static final boolean IS_LINUX;
    private static final boolean IS_MUSL_LIBC;
    static final BooleanSupplier NATIVE_BASE;
    static final BooleanSupplier LINUX_X86_64;
    static final BooleanSupplier LINUX_X86_64_MUSL;
    static final BooleanSupplier LINUX_AARCH64;
    static final BooleanSupplier LINUX_AARCH64_MUSL;
    static final BooleanSupplier MACOS_AARCH64;
    
    static {
        NATIVES_ENABLED = !Boolean.getBoolean("velocity.natives-disabled");
        final ByteBuf test = Unpooled.directBuffer();
        try {
            CAN_GET_MEMORYADDRESS = test.hasMemoryAddress();
        }
        finally {
            test.release();
        }
        final String osArch = System.getProperty("os.arch", "");
        IS_AMD64 = (osArch.equals("amd64") || osArch.equals("x86_64"));
        IS_AARCH64 = (osArch.equals("aarch64") || osArch.equals("arm64"));
        IS_LINUX = System.getProperty("os.name", "").equalsIgnoreCase("Linux");
        if (NativeConstraints.IS_LINUX) {
            boolean isMusl;
            try {
                final Process process = new ProcessBuilder(new String[] { "ldd", "--version" }).redirectErrorStream(true).start();
                process.waitFor();
                try (final InputStream reader = process.getInputStream()) {
                    final byte[] outputRaw = reader.readAllBytes();
                    final String output = new String(outputRaw, StandardCharsets.UTF_8);
                    isMusl = output.contains("musl");
                }
            }
            catch (final Exception e) {
                isMusl = false;
            }
            IS_MUSL_LIBC = isMusl;
        }
        else {
            IS_MUSL_LIBC = false;
        }
        NATIVE_BASE = (() -> NativeConstraints.NATIVES_ENABLED && NativeConstraints.CAN_GET_MEMORYADDRESS);
        LINUX_X86_64 = (() -> NativeConstraints.NATIVE_BASE.getAsBoolean() && NativeConstraints.IS_LINUX && NativeConstraints.IS_AMD64 && !NativeConstraints.IS_MUSL_LIBC);
        LINUX_X86_64_MUSL = (() -> NativeConstraints.NATIVE_BASE.getAsBoolean() && NativeConstraints.IS_LINUX && NativeConstraints.IS_AMD64 && NativeConstraints.IS_MUSL_LIBC);
        LINUX_AARCH64 = (() -> NativeConstraints.NATIVE_BASE.getAsBoolean() && NativeConstraints.IS_LINUX && NativeConstraints.IS_AARCH64 && !NativeConstraints.IS_MUSL_LIBC);
        LINUX_AARCH64_MUSL = (() -> NativeConstraints.NATIVE_BASE.getAsBoolean() && NativeConstraints.IS_LINUX && NativeConstraints.IS_AARCH64 && NativeConstraints.IS_MUSL_LIBC);
        MACOS_AARCH64 = (() -> NativeConstraints.NATIVE_BASE.getAsBoolean() && System.getProperty("os.name", "").equalsIgnoreCase("Mac OS X") && NativeConstraints.IS_AARCH64);
    }
}
