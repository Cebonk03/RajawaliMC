// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

public class AsyncStackTraceElement
{
    public static final String NATIVE_CALL = "native";
    private final String className;
    private final String methodName;
    private final String methodDescription;
    
    public AsyncStackTraceElement(final String className, final String methodName, final String methodDescription) {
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
