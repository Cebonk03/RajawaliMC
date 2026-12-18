// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.util;

import com.velocitypowered.natives.encryption.JavaVelocityCipher;
import com.velocitypowered.natives.encryption.NativeVelocityCipher;
import java.util.List;
import com.google.common.collect.ImmutableList;
import com.velocitypowered.natives.compression.JavaVelocityCompressor;
import com.velocitypowered.natives.compression.LibdeflateVelocityCompressor;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import java.io.InputStream;
import com.velocitypowered.natives.NativeSetupException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import com.velocitypowered.natives.encryption.VelocityCipherFactory;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;

public class Natives
{
    public static final NativeCodeLoader<VelocityCompressorFactory> compress;
    public static final NativeCodeLoader<VelocityCipherFactory> cipher;
    
    private Natives() {
        throw new AssertionError();
    }
    
    private static Runnable copyAndLoadNative(final String path) {
        return () -> {
            try {
                final InputStream nativeLib = Natives.class.getResourceAsStream(path);
                if (nativeLib == null) {
                    throw new IllegalStateException("Native library " + path + " not found.");
                }
                else {
                    final Path tempFile = createTemporaryNativeFilename(path.substring(path.lastIndexOf(46)));
                    Files.copy(nativeLib, tempFile, StandardCopyOption.REPLACE_EXISTING);
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        try {
                            Files.deleteIfExists(tempFile);
                        }
                        catch (final IOException ex) {}
                        return;
                    }));
                    try {
                        System.load(tempFile.toAbsolutePath().toString());
                    }
                    catch (final UnsatisfiedLinkError e) {
                        throw new NativeSetupException("Unable to load native " + String.valueOf(tempFile.toAbsolutePath()), (Throwable)e);
                    }
                }
            }
            catch (final IOException e2) {
                throw new NativeSetupException("Unable to copy natives", e2);
            }
        };
    }
    
    private static Path createTemporaryNativeFilename(final String ext) throws IOException {
        final String temporaryFolderPath = System.getProperty("velocity.natives-tmpdir");
        if (temporaryFolderPath != null) {
            return Files.createTempFile(Path.of(temporaryFolderPath, new String[0]), "native-", ext, (FileAttribute<?>[])new FileAttribute[0]);
        }
        return Files.createTempFile("native-", ext, (FileAttribute<?>[])new FileAttribute[0]);
    }
    
    static {
        compress = new NativeCodeLoader<VelocityCompressorFactory>((List<NativeCodeLoader.Variant<VelocityCompressorFactory>>)ImmutableList.of(new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64, copyAndLoadNative("/linux_x86_64/velocity-compress.so"), "libdeflate (Linux x86_64)", LibdeflateVelocityCompressor.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64_MUSL, copyAndLoadNative("/linux_x86_64/velocity-compress-musl.so"), "libdeflate (Linux x86_64, musl)", LibdeflateVelocityCompressor.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64, copyAndLoadNative("/linux_aarch64/velocity-compress.so"), "libdeflate (Linux aarch64)", LibdeflateVelocityCompressor.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64_MUSL, copyAndLoadNative("/linux_aarch64/velocity-compress-musl.so"), "libdeflate (Linux aarch64, musl)", LibdeflateVelocityCompressor.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.MACOS_AARCH64, copyAndLoadNative("/macos_arm64/velocity-compress.dylib"), "libdeflate (macOS ARM64 / Apple Silicon)", LibdeflateVelocityCompressor.FACTORY), new NativeCodeLoader.Variant(NativeCodeLoader.ALWAYS, () -> {}, "Java", JavaVelocityCompressor.FACTORY)));
        cipher = new NativeCodeLoader<VelocityCipherFactory>((List<NativeCodeLoader.Variant<VelocityCipherFactory>>)ImmutableList.of(new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64, copyAndLoadNative("/linux_x86_64/velocity-cipher.so"), "OpenSSL local (Linux x86_64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64, copyAndLoadNative("/linux_x86_64/velocity-cipher-ossl30x.so"), "OpenSSL 3.x.x (Linux x86_64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64, copyAndLoadNative("/linux_x86_64/velocity-cipher-ossl11x.so"), "OpenSSL 1.1.x (Linux x86_64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_X86_64_MUSL, copyAndLoadNative("/linux_x86_64/velocity-cipher-ossl30x-musl.so"), "OpenSSL 3.x.x (Linux x86_64, musl)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64, copyAndLoadNative("/linux_aarch64/velocity-cipher.so"), "OpenSSL local (Linux aarch64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64, copyAndLoadNative("/linux_aarch64/velocity-cipher-ossl30x.so"), "OpenSSL 3.x.x (Linux aarch64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64, copyAndLoadNative("/linux_aarch64/velocity-cipher-ossl11x.so"), "OpenSSL 1.1.x (Linux aarch64)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.LINUX_AARCH64_MUSL, copyAndLoadNative("/linux_aarch64/velocity-cipher-ossl30x-musl.so"), "OpenSSL 3.x.x (Linux aarch64, musl)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeConstraints.MACOS_AARCH64, copyAndLoadNative("/macos_arm64/velocity-cipher.dylib"), "native (macOS ARM64 / Apple Silicon)", NativeVelocityCipher.FACTORY), new NativeCodeLoader.Variant(NativeCodeLoader.ALWAYS, () -> {}, "Java", JavaVelocityCipher.FACTORY)));
    }
}
