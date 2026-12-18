/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async;

public class AsyncStackTraceElement {
    public static final String NATIVE_CALL = "native";
    private final String className;
    private final String methodName;
    private final String methodDescription;
    private static transient /* synthetic */ String LUchEMMasR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AsyncStackTraceElement(String className, String methodName, String methodDescription) {
        this.className = className;
        this.methodName = methodName;
        this.methodDescription = methodDescription;
    }

    public String getClassName() {
        return this.className;
    }

    public String getMethodName() {
        return this.methodName;
    }

    public String getMethodDescription() {
        return this.methodDescription;
    }
}

