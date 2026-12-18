/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.util;

import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.util.Set;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public final class DescriptorUtils {
    private static transient /* synthetic */ String ulYEUfOjtP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ClassDesc fromOwner(String owner) {
        return ClassDesc.ofDescriptor(Type.getObjectType(owner).getDescriptor());
    }

    public static String toOwner(ClassDesc desc) {
        return Type.getType(desc.descriptorString()).getInternalName();
    }

    public static ClassDesc desc(Class<?> clazz) {
        return clazz.describeConstable().orElseThrow();
    }

    public static MethodTypeDesc desc(Executable executable) {
        Method asmMethod;
        if (executable instanceof java.lang.reflect.Method) {
            java.lang.reflect.Method method = (java.lang.reflect.Method)executable;
            asmMethod = Method.getMethod(method);
        } else if (executable instanceof Constructor) {
            Constructor constructor = (Constructor)executable;
            asmMethod = Method.getMethod(constructor);
        } else {
            throw new IllegalArgumentException(executable + " isn't a constructor or method");
        }
        return MethodTypeDesc.ofDescriptor(asmMethod.getDescriptor());
    }

    public static MethodTypeDesc methodDesc(String descriptor) {
        return MethodTypeDesc.ofDescriptor(descriptor);
    }

    public static ClassDesc classDesc(String descriptor) {
        return ClassDesc.ofDescriptor(descriptor);
    }

    public static MethodTypeDesc replaceParameters(MethodTypeDesc descriptor, Predicate<? super ClassDesc> oldParam, ClassDesc newParam) {
        return DescriptorUtils.replaceParameters(descriptor, oldParam, newParam, null);
    }

    public static MethodTypeDesc replaceParameters(MethodTypeDesc descriptor, Predicate<? super ClassDesc> oldParam, ClassDesc newParam, @Nullable Set<? super Integer> positionCollector) {
        for (int i = 0; i < descriptor.parameterCount(); ++i) {
            if (!oldParam.test(descriptor.parameterType(i))) continue;
            descriptor = descriptor.changeParameterType(i, newParam);
            if (positionCollector == null) continue;
            positionCollector.add((Integer)i);
        }
        return descriptor;
    }

    private DescriptorUtils() {
    }
}

