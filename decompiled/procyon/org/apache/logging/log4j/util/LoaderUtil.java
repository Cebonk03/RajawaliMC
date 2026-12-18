// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.Objects;
import org.apache.logging.log4j.status.StatusLogger;
import java.security.Permission;
import java.util.Enumeration;
import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.net.URL;
import java.util.Collection;
import java.util.function.Supplier;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Constructor;
import java.security.AccessController;
import java.security.PrivilegedAction;
import org.apache.logging.log4j.Logger;

@InternalApi
public final class LoaderUtil
{
    private static final Logger LOGGER;
    public static final String IGNORE_TCCL_PROPERTY = "log4j.ignoreTCL";
    private static Boolean ignoreTCCL;
    static final RuntimePermission GET_CLASS_LOADER;
    static final LazyBoolean GET_CLASS_LOADER_DISABLED;
    private static final PrivilegedAction<ClassLoader> TCCL_GETTER;
    
    private LoaderUtil() {
    }
    
    public static ClassLoader getClassLoader() {
        return getClassLoader(LoaderUtil.class, null);
    }
    
    public static ClassLoader getClassLoader(final Class<?> class1, final Class<?> class2) {
        final PrivilegedAction<ClassLoader> action = () -> {
            final ClassLoader loader1 = (class1 == null) ? null : class1.getClassLoader();
            final ClassLoader loader2 = (class2 == null) ? null : class2.getClassLoader();
            final ClassLoader referenceLoader = LoaderUtil.GET_CLASS_LOADER_DISABLED.getAsBoolean() ? getThisClassLoader() : Thread.currentThread().getContextClassLoader();
            if (isChild(referenceLoader, loader1)) {
                return isChild(referenceLoader, loader2) ? referenceLoader : loader2;
            }
            else {
                return isChild(loader1, loader2) ? loader1 : loader2;
            }
        };
        return runPrivileged(action);
    }
    
    private static boolean isChild(final ClassLoader loader1, final ClassLoader loader2) {
        if (loader1 != null && loader2 != null) {
            ClassLoader parent;
            for (parent = loader1.getParent(); parent != null && parent != loader2; parent = parent.getParent()) {}
            return parent != null;
        }
        return loader1 != null;
    }
    
    public static ClassLoader getThreadContextClassLoader() {
        try {
            return LoaderUtil.GET_CLASS_LOADER_DISABLED.getAsBoolean() ? getThisClassLoader() : runPrivileged(LoaderUtil.TCCL_GETTER);
        }
        catch (final SecurityException ignored) {
            return null;
        }
    }
    
    private static ClassLoader getThisClassLoader() {
        return LoaderUtil.class.getClassLoader();
    }
    
    private static <T> T runPrivileged(final PrivilegedAction<T> action) {
        return (System.getSecurityManager() != null) ? AccessController.doPrivileged(action) : action.run();
    }
    
    public static boolean isClassAvailable(final String className) {
        try {
            loadClass(className);
            return true;
        }
        catch (final ClassNotFoundException | LinkageError e) {
            return false;
        }
        catch (final Throwable error) {
            LoaderUtil.LOGGER.error("Unknown error while checking existence of class `{}`", className, error);
            return false;
        }
    }
    
    public static Class<?> loadClass(final String className) throws ClassNotFoundException {
        ClassLoader classLoader = isIgnoreTccl() ? getThisClassLoader() : getThreadContextClassLoader();
        if (classLoader == null) {
            classLoader = getThisClassLoader();
        }
        return Class.forName(className, true, classLoader);
    }
    
    public static Class<?> loadClassUnchecked(final String className) {
        try {
            return loadClass(className);
        }
        catch (final ClassNotFoundException e) {
            final NoClassDefFoundError error = new NoClassDefFoundError(e.getMessage());
            error.initCause(e);
            throw error;
        }
    }
    
    public static <T> T newInstanceOf(final Class<T> clazz) throws InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        final Constructor<T> constructor = clazz.getDeclaredConstructor((Class<?>[])new Class[0]);
        return constructor.newInstance(new Object[0]);
    }
    
    public static <T> T newInstanceOfUnchecked(final Class<T> clazz) {
        try {
            return (T)newInstanceOf((Class<Object>)clazz);
        }
        catch (final NoSuchMethodException e) {
            final NoSuchMethodError error = new NoSuchMethodError(e.getMessage());
            error.initCause(e);
            throw error;
        }
        catch (final InvocationTargetException e2) {
            final Throwable cause = e2.getCause();
            throw new InternalException(cause);
        }
        catch (final InstantiationException e3) {
            final InstantiationError error2 = new InstantiationError(e3.getMessage());
            error2.initCause(e3);
            throw error2;
        }
        catch (final IllegalAccessException e4) {
            final IllegalAccessError error3 = new IllegalAccessError(e4.getMessage());
            error3.initCause(e4);
            throw error3;
        }
    }
    
    public static <T> T newInstanceOf(final String className) throws ClassNotFoundException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {
        final Class<T> clazz = Cast.cast(loadClass(className));
        return newInstanceOf(clazz);
    }
    
    public static <T> T newCheckedInstanceOfProperty(final String propertyName, final Class<T> clazz) throws ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        return newCheckedInstanceOfProperty(propertyName, clazz, () -> null);
    }
    
    public static <T> T newCheckedInstanceOfProperty(final String propertyName, final Class<T> clazz, final Supplier<T> defaultSupplier) throws ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        final String className = PropertiesUtil.getProperties().getStringProperty(propertyName);
        if (className == null) {
            return defaultSupplier.get();
        }
        return newCheckedInstanceOf(className, clazz);
    }
    
    public static <T> T newInstanceOfUnchecked(final String className) {
        final Class<T> clazz = Cast.cast(loadClassUnchecked(className));
        return newInstanceOfUnchecked(clazz);
    }
    
    public static <T> T newCheckedInstanceOf(final String className, final Class<T> clazz) throws ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        return newInstanceOf((Class<T>)loadClass(className).asSubclass(clazz));
    }
    
    public static <T> T newInstanceOfUnchecked(final String className, final Class<T> supertype) {
        final Class<? extends T> clazz = loadClassUnchecked(className).asSubclass(supertype);
        return newInstanceOfUnchecked((Class<T>)clazz);
    }
    
    private static boolean isIgnoreTccl() {
        if (LoaderUtil.ignoreTCCL == null) {
            final String ignoreTccl = PropertiesUtil.getProperties().getStringProperty("log4j.ignoreTCL", null);
            LoaderUtil.ignoreTCCL = (ignoreTccl != null && !"false".equalsIgnoreCase(ignoreTccl.trim()));
        }
        return LoaderUtil.ignoreTCCL;
    }
    
    public static Collection<URL> findResources(final String resource) {
        return findResources(resource, true);
    }
    
    static Collection<URL> findResources(final String resource, final boolean useTccl) {
        final Collection<UrlResource> urlResources = findUrlResources(resource, useTccl);
        final Collection<URL> resources = new LinkedHashSet<URL>(urlResources.size());
        for (final UrlResource urlResource : urlResources) {
            resources.add(urlResource.getUrl());
        }
        return resources;
    }
    
    static Collection<UrlResource> findUrlResources(final String resource, final boolean useTccl) {
        final ClassLoader[] candidates = { useTccl ? getThreadContextClassLoader() : null, LoaderUtil.class.getClassLoader(), LoaderUtil.GET_CLASS_LOADER_DISABLED.getAsBoolean() ? null : ClassLoader.getSystemClassLoader() };
        final Collection<UrlResource> resources = new LinkedHashSet<UrlResource>();
        for (final ClassLoader cl : candidates) {
            if (cl != null) {
                try {
                    final Enumeration<URL> resourceEnum = cl.getResources(resource);
                    while (resourceEnum.hasMoreElements()) {
                        resources.add(new UrlResource(cl, resourceEnum.nextElement()));
                    }
                }
                catch (final IOException error) {
                    LoaderUtil.LOGGER.error("failed to collect resources of name `{}`", resource, error);
                }
            }
        }
        return resources;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        GET_CLASS_LOADER = new RuntimePermission("getClassLoader");
        GET_CLASS_LOADER_DISABLED = new LazyBoolean(() -> {
            if (System.getSecurityManager() == null) {
                return false;
            }
            else {
                try {
                    AccessController.checkPermission(LoaderUtil.GET_CLASS_LOADER);
                    return false;
                }
                catch (final SecurityException ignored) {
                    try {
                        AccessController.doPrivileged(() -> {
                            AccessController.checkPermission(LoaderUtil.GET_CLASS_LOADER);
                            return null;
                        });
                        return false;
                    }
                    catch (final SecurityException ignore) {
                        return true;
                    }
                }
            }
        });
        TCCL_GETTER = new ThreadContextClassLoaderGetter(null);
    }
    
    private static class ThreadContextClassLoaderGetter implements PrivilegedAction<ClassLoader>
    {
        @Override
        public ClassLoader run() {
            final ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
            if (contextClassLoader != null) {
                return contextClassLoader;
            }
            final ClassLoader thisClassLoader = getThisClassLoader();
            if (thisClassLoader != null || LoaderUtil.GET_CLASS_LOADER_DISABLED.getAsBoolean()) {
                return thisClassLoader;
            }
            return ClassLoader.getSystemClassLoader();
        }
    }
    
    static class UrlResource
    {
        private final ClassLoader classLoader;
        private final URL url;
        
        UrlResource(final ClassLoader classLoader, final URL url) {
            this.classLoader = classLoader;
            this.url = url;
        }
        
        public ClassLoader getClassLoader() {
            return this.classLoader;
        }
        
        public URL getUrl() {
            return this.url;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof UrlResource)) {
                return false;
            }
            final UrlResource that = (UrlResource)o;
            return Objects.equals(this.classLoader, that.classLoader) && Objects.equals(this.url, that.url);
        }
        
        @Override
        public int hashCode() {
            return Objects.hashCode(this.classLoader) + Objects.hashCode(this.url);
        }
    }
}
