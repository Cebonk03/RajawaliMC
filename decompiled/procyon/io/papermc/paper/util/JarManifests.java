// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.Collections;
import java.util.WeakHashMap;
import java.io.InputStream;
import java.io.IOException;
import java.net.URL;
import java.util.jar.Manifest;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class JarManifests
{
    private static final Map<ClassLoader, Manifest> MANIFESTS;
    
    private JarManifests() {
    }
    
    public static Manifest manifest(final Class<?> clazz) {
        return JarManifests.MANIFESTS.computeIfAbsent(clazz.getClassLoader(), classLoader -> {
            final String classLocation = "/" + clazz.getName().replace(".", "/") + ".class";
            final URL resource = clazz.getResource(classLocation);
            if (resource == null) {
                return null;
            }
            else {
                final String classFilePath = resource.toString().replace("\\", "/");
                final String archivePath = classFilePath.substring(0, classFilePath.length() - classLocation.length());
                try (final InputStream stream = new URL(archivePath + "/META-INF/MANIFEST.MF").openStream()) {
                    return new Manifest(stream);
                }
                catch (final IOException ex) {
                    return null;
                }
            }
        });
    }
    
    static {
        MANIFESTS = Collections.synchronizedMap(new WeakHashMap<ClassLoader, Manifest>());
    }
}
