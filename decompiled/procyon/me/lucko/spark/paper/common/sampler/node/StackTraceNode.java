// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.node;

import java.util.Objects;

public final class StackTraceNode extends AbstractNode
{
    public static final int NULL_LINE_NUMBER = -1;
    private final Description description;
    
    public StackTraceNode(final Description description) {
        this.description = description;
    }
    
    public String getClassName() {
        return this.description.className();
    }
    
    public String getMethodName() {
        return this.description.methodName();
    }
    
    public String getMethodDescription() {
        return (this.description instanceof AsyncDescription) ? ((AsyncDescription)this.description).methodDescription() : null;
    }
    
    public int getLineNumber() {
        return (this.description instanceof StackTraceNode.JavaDescription) ? ((StackTraceNode.JavaDescription)this.description).lineNumber() : -1;
    }
    
    public int getParentLineNumber() {
        return (this.description instanceof StackTraceNode.JavaDescription) ? ((StackTraceNode.JavaDescription)this.description).parentLineNumber() : -1;
    }
    
    public static final class AsyncDescription implements Description
    {
        private final String className;
        private final String methodName;
        private final String methodDescription;
        private final int hash;
        
        public AsyncDescription(final String className, final String methodName, final String methodDescription) {
            this.className = className;
            this.methodName = methodName;
            this.methodDescription = methodDescription;
            this.hash = Objects.hash(this.className, this.methodName, this.methodDescription);
        }
        
        @Override
        public String className() {
            return this.className;
        }
        
        @Override
        public String methodName() {
            return this.methodName;
        }
        
        public String methodDescription() {
            return this.methodDescription;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final AsyncDescription description = (AsyncDescription)o;
            return this.hash == description.hash && this.className.equals(description.className) && this.methodName.equals(description.methodName) && Objects.equals(this.methodDescription, description.methodDescription);
        }
        
        @Override
        public int hashCode() {
            return this.hash;
        }
    }
    
    public interface Description
    {
        String className();
        
        String methodName();
    }
    
    @FunctionalInterface
    public interface Describer<T>
    {
        Description describe(final T p0, final T p1);
    }
}
