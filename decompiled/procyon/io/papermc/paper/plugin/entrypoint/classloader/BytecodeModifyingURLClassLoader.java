// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader;

import java.io.UncheckedIOException;
import java.util.Objects;
import java.net.JarURLConnection;
import java.util.jar.Attributes;
import java.io.InputStream;
import java.util.jar.Manifest;
import java.security.CodeSource;
import java.security.CodeSigner;
import java.net.URI;
import java.io.IOException;
import org.objectweb.asm.ClassVisitor;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ClassReader;
import java.util.concurrent.ConcurrentHashMap;
import java.net.URL;
import java.util.Map;
import java.util.function.Function;
import java.net.URLClassLoader;

public final class BytecodeModifyingURLClassLoader extends URLClassLoader
{
    private static final Object MISSING_MANIFEST;
    private final Function<byte[], byte[]> modifier;
    private final Map<String, Object> manifests;
    
    public BytecodeModifyingURLClassLoader(final URL[] urls, final ClassLoader parent, final Function<byte[], byte[]> modifier) {
        super(urls, parent);
        this.manifests = new ConcurrentHashMap<String, Object>();
        this.modifier = modifier;
    }
    
    public BytecodeModifyingURLClassLoader(final URL[] urls, final ClassLoader parent) {
        this(urls, parent, bytes -> {
            final ClassReader classReader = new ClassReader(bytes);
            final ClassWriter classWriter = new ClassWriter(classReader, 0);
            final ClassVisitor visitor = ReflectionRemapper.visitor(classWriter);
            if (visitor == classWriter) {
                return bytes;
            }
            else {
                classReader.accept(visitor, 0);
                return classWriter.toByteArray();
            }
        });
    }
    
    @Override
    protected Class<?> findClass(final String name) throws ClassNotFoundException {
        final String path = name.replace('.', '/').concat(".class");
        final URL url = this.findResource(path);
        Class<?> result = null;
        Label_0052: {
            if (url != null) {
                try {
                    result = this.defineClass(name, url);
                    break Label_0052;
                }
                catch (final IOException e) {
                    throw new ClassNotFoundException(name, e);
                }
            }
            result = null;
        }
        if (result == null) {
            throw new ClassNotFoundException(name);
        }
        return result;
    }
    
    private Class<?> defineClass(final String name, final URL url) throws IOException {
        final int i = name.lastIndexOf(46);
        if (i != -1) {
            final String pkgname = name.substring(0, i);
            final Manifest man = this.manifestFor(url);
            final URL jarUrl = URI.create(jarName(url)).toURL();
            if (this.getAndVerifyPackage(pkgname, man, jarUrl) == null) {
                try {
                    if (man != null) {
                        this.definePackage(pkgname, man, jarUrl);
                    }
                    else {
                        this.definePackage(pkgname, null, null, null, null, null, null, null);
                    }
                }
                catch (final IllegalArgumentException iae) {
                    if (this.getAndVerifyPackage(pkgname, man, jarUrl) == null) {
                        throw new AssertionError("Cannot find package " + pkgname);
                    }
                }
            }
        }
        byte[] bytes;
        try (final InputStream is = url.openStream()) {
            bytes = is.readAllBytes();
        }
        final byte[] modified = this.modifier.apply(bytes);
        final CodeSource cs = new CodeSource(url, (CodeSigner[])null);
        return this.defineClass(name, modified, 0, modified.length, cs);
    }
    
    private Package getAndVerifyPackage(final String pkgname, final Manifest man, final URL url) {
        final Package pkg = this.getDefinedPackage(pkgname);
        if (pkg != null) {
            if (pkg.isSealed()) {
                if (!pkg.isSealed(url)) {
                    throw new SecurityException("sealing violation: package " + pkgname + " is sealed");
                }
            }
            else if (man != null && this.isSealed(pkgname, man)) {
                throw new SecurityException("sealing violation: can't seal package " + pkgname + ": already loaded");
            }
        }
        return pkg;
    }
    
    private boolean isSealed(final String name, final Manifest man) {
        Attributes attr = man.getAttributes(name.replace('.', '/').concat("/"));
        String sealed = null;
        if (attr != null) {
            sealed = attr.getValue(Attributes.Name.SEALED);
        }
        if (sealed == null && (attr = man.getMainAttributes()) != null) {
            sealed = attr.getValue(Attributes.Name.SEALED);
        }
        return "true".equalsIgnoreCase(sealed);
    }
    
    private Manifest manifestFor(final URL url) throws IOException {
        Manifest man = null;
        if (url.getProtocol().equals("jar")) {
            try {
                final Object computedManifest = this.manifests.computeIfAbsent(jarName(url), $ -> {
                    try {
                        final Manifest m = ((JarURLConnection)url.openConnection()).getManifest();
                        return Objects.requireNonNullElse(m, BytecodeModifyingURLClassLoader.MISSING_MANIFEST);
                    }
                    catch (final IOException e3) {
                        throw new UncheckedIOException(e3);
                    }
                });
                if (computedManifest instanceof final Manifest manifest) {
                    final Manifest found = man = manifest;
                }
            }
            catch (final UncheckedIOException e) {
                throw e.getCause();
            }
            catch (final IllegalArgumentException e2) {
                throw new IOException(e2);
            }
        }
        return man;
    }
    
    private static String jarName(final URL sourceUrl) {
        final int exclamationIdx = sourceUrl.getPath().lastIndexOf(33);
        if (exclamationIdx != -1) {
            return sourceUrl.getPath().substring(0, exclamationIdx);
        }
        throw new IllegalArgumentException("Could not find jar for URL " + String.valueOf(sourceUrl));
    }
    
    static {
        ClassLoader.registerAsParallelCapable();
        MISSING_MANIFEST = new Object();
    }
}
