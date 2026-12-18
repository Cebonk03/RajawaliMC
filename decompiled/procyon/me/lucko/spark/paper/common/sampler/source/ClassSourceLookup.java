// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.source;

import me.lucko.spark.paper.common.util.classfinder.ClassFinder;
import java.util.function.Supplier;
import java.util.logging.Level;
import me.lucko.spark.paper.common.SparkPlatform;

public interface ClassSourceLookup
{
    public static final ClassSourceLookup NO_OP = new ClassSourceLookup.ClassSourceLookup$1();
    
    String identify(final Class<?> p0) throws Exception;
    
    default String identify(final ClassSourceLookup.MethodCall methodCall) throws Exception {
        return null;
    }
    
    default String identify(final ClassSourceLookup.MethodCallByLine methodCall) throws Exception {
        return null;
    }
    
    default ClassSourceLookup create(final SparkPlatform platform) {
        try {
            return platform.createClassSourceLookup();
        }
        catch (final Exception e) {
            platform.getPlugin().log(Level.WARNING, "Failed to create ClassSourceLookup", e);
            return ClassSourceLookup.NO_OP;
        }
    }
    
    default ClassSourceLookup.Visitor createVisitor(final ClassSourceLookup lookup, final Supplier<ClassFinder> classFinderSupplier) {
        if (lookup == ClassSourceLookup.NO_OP) {
            return (ClassSourceLookup.Visitor)ClassSourceLookup.NoOpVisitor.INSTANCE;
        }
        return (ClassSourceLookup.Visitor)new ClassSourceLookup.VisitorImpl(lookup, (ClassFinder)classFinderSupplier.get());
    }
}
