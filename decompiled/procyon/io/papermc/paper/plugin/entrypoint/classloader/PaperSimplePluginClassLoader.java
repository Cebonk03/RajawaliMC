// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader;

import java.security.CodeSigner;
import java.io.InputStream;
import java.util.jar.JarEntry;
import java.security.CodeSource;
import java.util.zip.ZipEntry;
import java.util.Objects;
import io.papermc.paper.plugin.util.NamespaceChecker;
import java.util.Enumeration;
import java.io.IOException;
import java.util.jar.JarFile;
import java.net.URL;
import java.util.jar.Manifest;
import java.nio.file.Path;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;
import java.net.URLClassLoader;

@ApiStatus.Internal
public class PaperSimplePluginClassLoader extends URLClassLoader
{
    protected final PluginMeta configuration;
    protected final Path source;
    protected final Manifest jarManifest;
    protected final URL jarUrl;
    protected final JarFile jar;
    
    public PaperSimplePluginClassLoader(final Path source, final JarFile file, final PluginMeta configuration, final ClassLoader parentLoader) throws IOException {
        super(source.getFileName().toString(), new URL[] { source.toUri().toURL() }, parentLoader);
        this.source = source;
        this.jarManifest = file.getManifest();
        this.jarUrl = source.toUri().toURL();
        this.configuration = configuration;
        this.jar = file;
    }
    
    @Override
    public URL getResource(final String name) {
        return this.findResource(name);
    }
    
    @Override
    public Enumeration<URL> getResources(final String name) throws IOException {
        return this.findResources(name);
    }
    
    @Override
    protected Class<?> findClass(final String name) throws ClassNotFoundException {
        NamespaceChecker.validateNameSpaceForClassloading(name);
        final String path = name.replace('.', '/').concat(".class");
        JarEntry entry;
        try {
            entry = this.jar.getJarEntry(path);
        }
        catch (final IllegalStateException zipFileClosed) {
            final String pluginName = Objects.requireNonNullElse(this.configuration.getName(), "<uninit>");
            throw new IllegalStateException("The paper plugin classloader for " + pluginName + " has thrown a zip file error.", (Throwable)zipFileClosed);
        }
        if (entry == null) {
            throw new ClassNotFoundException(name);
        }
        byte[] classBytes;
        try (final InputStream is = this.jar.getInputStream(entry)) {
            classBytes = is.readAllBytes();
        }
        catch (final IOException ex) {
            throw new ClassNotFoundException(name, ex);
        }
        classBytes = ClassloaderBytecodeModifier.bytecodeModifier().modify(this.configuration, classBytes);
        final int dot = name.lastIndexOf(46);
        if (dot != -1) {
            final String pkgName = name.substring(0, dot);
            if (this.getDefinedPackage(pkgName) == null) {
                try {
                    if (this.jarManifest != null) {
                        this.definePackage(pkgName, this.jarManifest, this.jarUrl);
                    }
                    else {
                        this.definePackage(pkgName, null, null, null, null, null, null, null);
                    }
                }
                catch (final IllegalArgumentException ex2) {
                    if (this.getDefinedPackage(pkgName) == null) {
                        throw new IllegalStateException("Cannot find package " + pkgName);
                    }
                }
            }
        }
        final CodeSigner[] signers = entry.getCodeSigners();
        final CodeSource source = new CodeSource(this.jarUrl, signers);
        return this.defineClass(name, classBytes, 0, classBytes.length, source);
    }
    
    @Override
    public String toString() {
        return "PaperSimplePluginClassLoader{configuration=" + String.valueOf(this.configuration) + ", source=" + String.valueOf(this.source) + ", jarManifest=" + String.valueOf(this.jarManifest) + ", jarUrl=" + String.valueOf(this.jarUrl) + ", jar=" + String.valueOf(this.jar);
    }
    
    static {
        ClassLoader.registerAsParallelCapable();
    }
}
