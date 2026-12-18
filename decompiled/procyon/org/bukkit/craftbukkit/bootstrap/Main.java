// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.bootstrap;

import java.security.DigestOutputStream;
import java.io.OutputStream;
import java.nio.file.OpenOption;
import java.security.MessageDigest;
import java.io.IOException;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.util.Iterator;
import java.util.function.Function;
import java.io.InputStream;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.lang.invoke.MethodHandle;
import java.util.List;
import java.nio.file.Path;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.net.URLClassLoader;
import java.net.URL;
import java.util.ArrayList;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.io.BufferedReader;

public class Main
{
    public static void main(final String[] argv) {
        new Main().run(argv);
    }
    
    private void run(final String[] argv) {
        try {
            final String defaultMainClassName = this.readResource("main-class", BufferedReader::readLine);
            final String mainClassName = System.getProperty("bundlerMainClass", defaultMainClassName);
            final String repoDir = System.getProperty("bundlerRepoDir", "bundler");
            final Path outputDir = Paths.get(repoDir, new String[0]).toAbsolutePath();
            if (!Files.isDirectory(outputDir, new LinkOption[0])) {
                Files.createDirectories(outputDir, (FileAttribute<?>[])new FileAttribute[0]);
            }
            System.out.println("Unbundling libraries to " + String.valueOf(outputDir));
            final boolean readOnly = Boolean.getBoolean("bundlerReadOnly");
            final List<URL> extractedUrls = new ArrayList<URL>();
            this.readAndExtractDir("versions", outputDir, extractedUrls, readOnly);
            this.readAndExtractDir("libraries", outputDir, extractedUrls, readOnly);
            if (mainClassName == null || mainClassName.isEmpty()) {
                System.out.println("Empty main class specified, exiting");
                System.exit(0);
            }
            final URLClassLoader classLoader = new URLClassLoader(extractedUrls.toArray(new URL[0]));
            System.out.println("Starting server");
            final Thread runThread = new Thread(() -> {
                try {
                    final Class<?> mainClass = Class.forName(mainClassName, true, classLoader);
                    final MethodHandle mainHandle = MethodHandles.lookup().findStatic(mainClass, "main", MethodType.methodType(Void.TYPE, String[].class)).asFixedArity();
                    mainHandle.invoke(argv);
                }
                catch (final Throwable t) {
                    Thrower.INSTANCE.sneakyThrow(t);
                }
                return;
            }, "ServerMain");
            runThread.setContextClassLoader(classLoader);
            runThread.start();
        }
        catch (final Exception e) {
            e.printStackTrace(System.out);
            System.out.println("Failed to extract server libraries, exiting");
        }
    }
    
    private <T> T readResource(final String resource, final ResourceParser<T> parser) throws Exception {
        final String fullPath = "/META-INF/" + resource;
        try (final InputStream is = this.getClass().getResourceAsStream(fullPath)) {
            if (is == null) {
                throw new IllegalStateException("Resource " + fullPath + " not found");
            }
            return parser.parse(new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8)));
        }
    }
    
    private void readAndExtractDir(final String subdir, final Path outputDir, final List<URL> extractedUrls, final boolean readOnly) throws Exception {
        final List<FileEntry> entries = this.readResource(subdir + ".list", reader -> reader.lines().map((Function<? super String, ?>)FileEntry::parseLine).toList());
        final Path subdirPath = outputDir.resolve(subdir);
        for (final FileEntry entry : entries) {
            if (entry.path.startsWith("minecraft-server")) {
                continue;
            }
            final Path outputFile = subdirPath.resolve(entry.path);
            if (!readOnly) {
                this.checkAndExtractJar(subdir, entry, outputFile);
            }
            extractedUrls.add(outputFile.toUri().toURL());
        }
    }
    
    private void checkAndExtractJar(final String subdir, final FileEntry entry, final Path outputFile) throws Exception {
        if (!Files.exists(outputFile, new LinkOption[0]) || !checkIntegrity(outputFile, entry.hash())) {
            System.out.printf("Unpacking %s (%s:%s) to %s%n", entry.path, subdir, entry.id, outputFile);
            this.extractJar(subdir, entry.path, outputFile);
        }
    }
    
    private void extractJar(final String subdir, final String jarPath, final Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        try (final InputStream input = this.getClass().getResourceAsStream("/META-INF/" + subdir + "/" + jarPath)) {
            if (input == null) {
                throw new IllegalStateException("Declared library " + jarPath + " not found");
            }
            Files.copy(input, outputFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }
    
    private static boolean checkIntegrity(final Path file, final String expectedHash) throws Exception {
        final MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (final InputStream output = Files.newInputStream(file, new OpenOption[0])) {
            output.transferTo(new DigestOutputStream(OutputStream.nullOutputStream(), digest));
            final String actualHash = byteToHex(digest.digest());
            if (actualHash.equalsIgnoreCase(expectedHash)) {
                final boolean b = true;
                if (output != null) {
                    output.close();
                }
                return b;
            }
            System.out.printf("Expected file %s to have hash %s, but got %s%n", file, expectedHash, actualHash);
        }
        return false;
    }
    
    private static String byteToHex(final byte[] bytes) {
        final StringBuilder result = new StringBuilder(bytes.length * 2);
        for (final byte b : bytes) {
            result.append(Character.forDigit(b >> 4 & 0xF, 16));
            result.append(Character.forDigit(b >> 0 & 0xF, 16));
        }
        return result.toString();
    }
    
    record FileEntry(String hash, String id, String path) {
        public static FileEntry parseLine(final String line) {
            final String[] fields = line.split(" ");
            if (fields.length != 2) {
                throw new IllegalStateException("Malformed library entry: " + line);
            }
            final String path = fields[1].substring(1);
            return new FileEntry(fields[0], path, path);
        }
    }
    
    private static class Thrower<T extends Throwable>
    {
        private static final Thrower<RuntimeException> INSTANCE;
        
        public void sneakyThrow(final Throwable exception) throws T, Throwable {
            throw exception;
        }
        
        static {
            INSTANCE = new Thrower<RuntimeException>();
        }
    }
    
    @FunctionalInterface
    private interface ResourceParser<T>
    {
        T parse(final BufferedReader p0) throws Exception;
    }
}
