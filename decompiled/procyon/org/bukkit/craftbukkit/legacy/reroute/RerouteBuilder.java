// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.ApiVersion;
import java.lang.annotation.Annotation;
import org.objectweb.asm.Type;
import java.lang.reflect.Method;
import java.lang.reflect.AnnotatedElement;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.List;

public class RerouteBuilder
{
    private final List<Class<?>> classes;
    private final Predicate<String> compatibilityPresent;
    
    private RerouteBuilder(final Predicate<String> compatibilityPresent) {
        this.classes = new ArrayList<Class<?>>();
        this.compatibilityPresent = compatibilityPresent;
    }
    
    public static RerouteBuilder create(final Predicate<String> compatibilityPresent) {
        return new RerouteBuilder(compatibilityPresent);
    }
    
    public RerouteBuilder forClass(final Class<?> clazz) {
        this.classes.add(clazz);
        return this;
    }
    
    public Reroute build() {
        final Map<String, Reroute.RerouteDataHolder> rerouteDataHolderMap = new HashMap<String, Reroute.RerouteDataHolder>();
        for (final Class<?> clazz : this.classes) {
            final List<RerouteMethodData> data = buildFromClass(clazz, this.compatibilityPresent);
            data.forEach(value -> rerouteDataHolderMap.computeIfAbsent(value.methodKey(), v -> new Reroute.RerouteDataHolder()).add(value));
        }
        return new Reroute(rerouteDataHolderMap);
    }
    
    private static List<RerouteMethodData> buildFromClass(final Class<?> clazz, final Predicate<String> compatibilityPresent) {
        Preconditions.checkArgument(!clazz.isInterface(), (Object)"Interface Classes are currently not supported");
        final List<RerouteMethodData> result = new ArrayList<RerouteMethodData>();
        final boolean shouldInclude = shouldInclude(getRequireCompatibility(clazz), true, compatibilityPresent);
        for (final Method method : clazz.getDeclaredMethods()) {
            if (isMethodValid(method)) {
                if (shouldInclude(getRequireCompatibility(method), shouldInclude, compatibilityPresent)) {
                    result.add(buildFromMethod(method));
                }
            }
        }
        return result;
    }
    
    private static RerouteMethodData buildFromMethod(final Method method) {
        final RerouteReturn rerouteReturn = new RerouteReturn(Type.getReturnType(method));
        final List<RerouteArgument> arguments = new ArrayList<RerouteArgument>();
        final List<RerouteArgument> sourceArguments = new ArrayList<RerouteArgument>();
        for (final Parameter parameter : method.getParameters()) {
            final Type type = Type.getType(parameter.getType());
            int count = 0;
            boolean injectPluginName = false;
            boolean injectPluginVersion = false;
            String injectCompatibility = null;
            if (parameter.isAnnotationPresent(InjectPluginName.class)) {
                if (parameter.getType() != String.class) {
                    throw new RuntimeException("Plugin name argument must be of type name, but got " + String.valueOf(parameter.getType()));
                }
                injectPluginName = true;
                ++count;
            }
            if (parameter.isAnnotationPresent(InjectPluginVersion.class)) {
                if (parameter.getType() != ApiVersion.class) {
                    throw new RuntimeException("Plugin version argument must be of type ApiVersion, but got " + String.valueOf(parameter.getType()));
                }
                injectPluginVersion = true;
                ++count;
            }
            if (parameter.isAnnotationPresent(InjectCompatibility.class)) {
                if (parameter.getType() != Boolean.TYPE) {
                    throw new RuntimeException("Compatibility argument must be of type boolean, but got " + String.valueOf(parameter.getType()));
                }
                injectCompatibility = parameter.getAnnotation(InjectCompatibility.class).value();
                ++count;
            }
            if (count > 1) {
                throw new RuntimeException("Wtf?");
            }
            final RerouteArgumentType rerouteArgumentType = parameter.getAnnotation(RerouteArgumentType.class);
            if (count == 1 && rerouteArgumentType != null) {
                throw new RuntimeException("Wtf?");
            }
            Type sourceType;
            if (rerouteArgumentType != null) {
                sourceType = Type.getObjectType(rerouteArgumentType.value());
            }
            else {
                sourceType = type;
            }
            final RerouteArgument argument = new RerouteArgument(type, sourceType, injectPluginName, injectPluginVersion, injectCompatibility);
            arguments.add(argument);
            if (count == 0) {
                sourceArguments.add(argument);
            }
        }
        final RerouteStatic rerouteStatic = method.getAnnotation(RerouteStatic.class);
        Type sourceOwner;
        if (rerouteStatic != null) {
            sourceOwner = Type.getObjectType(rerouteStatic.value());
        }
        else {
            if (sourceArguments.isEmpty()) {
                throw new RuntimeException("Source argument list is empty, no owner class found");
            }
            final RerouteArgument argument2 = sourceArguments.getFirst();
            sourceOwner = argument2.sourceType();
            sourceArguments.remove(argument2);
        }
        final RerouteReturnType rerouteReturnType = method.getAnnotation(RerouteReturnType.class);
        Type returnType;
        if (rerouteReturnType != null) {
            returnType = Type.getObjectType(rerouteReturnType.value());
        }
        else {
            returnType = rerouteReturn.type();
        }
        final Type sourceDesc = Type.getMethodType(returnType, (Type[])sourceArguments.stream().map((Function<? super Object, ?>)RerouteArgument::sourceType).toArray(Type[]::new));
        final RerouteMethodName rerouteMethodName = method.getAnnotation(RerouteMethodName.class);
        String methodName;
        if (rerouteMethodName != null) {
            methodName = rerouteMethodName.value();
        }
        else {
            methodName = method.getName();
        }
        final String methodKey = sourceDesc.getDescriptor() + methodName;
        final Type targetType = Type.getType(method);
        final boolean inBukkit = !method.isAnnotationPresent(NotInBukkit.class) && !method.getDeclaringClass().isAnnotationPresent(NotInBukkit.class);
        RequirePluginVersionData requiredPluginVersion = null;
        if (method.isAnnotationPresent(RequirePluginVersion.class)) {
            requiredPluginVersion = RequirePluginVersionData.create(method.getAnnotation(RequirePluginVersion.class));
        }
        else if (method.getDeclaringClass().isAnnotationPresent(RequirePluginVersion.class)) {
            requiredPluginVersion = RequirePluginVersionData.create(method.getDeclaringClass().getAnnotation(RequirePluginVersion.class));
        }
        return new RerouteMethodData(methodKey, sourceDesc, sourceOwner, methodName, rerouteStatic != null, targetType, Type.getInternalName(method.getDeclaringClass()), method.getName(), arguments, rerouteReturn, inBukkit, requiredPluginVersion);
    }
    
    private static boolean isMethodValid(final Method method) {
        return !method.isBridge() && !method.isSynthetic() && Modifier.isPublic(method.getModifiers()) && Modifier.isStatic(method.getModifiers()) && !method.isAnnotationPresent(DoNotReroute.class);
    }
    
    private static String getRequireCompatibility(final AnnotatedElement element) {
        final RequireCompatibility annotation = element.getAnnotation(RequireCompatibility.class);
        if (annotation == null) {
            return null;
        }
        return annotation.value();
    }
    
    private static boolean shouldInclude(final String string, final boolean parent, final Predicate<String> compatibilityPresent) {
        if (string == null) {
            return parent;
        }
        return compatibilityPresent.test(string);
    }
}
