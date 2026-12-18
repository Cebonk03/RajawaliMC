// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap.reflect;

import io.papermc.asm.ClassInfoProvider;
import io.papermc.reflectionrewriter.DefineClassRule;
import java.util.Collection;
import io.papermc.reflectionrewriter.BaseReflectionRules;
import io.papermc.asm.rules.RewriteRule;
import java.lang.reflect.Method;
import java.lang.invoke.MethodHandles;
import io.papermc.reflectionrewriter.proxygenerator.ProxyGenerator;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ClassReader;
import io.papermc.paper.util.MappingEnvironment;
import org.objectweb.asm.ClassVisitor;
import io.papermc.asm.RewriteRuleVisitorFactory;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class ReflectionRemapper
{
    private static final String PAPER_REFLECTION_HOLDER = "io.papermc.paper.pluginremap.reflect.PaperReflectionHolder";
    private static final String PAPER_REFLECTION_HOLDER_DESC;
    private static final RewriteRuleVisitorFactory VISITOR_FACTORY;
    
    private ReflectionRemapper() {
    }
    
    public static ClassVisitor visitor(final ClassVisitor parent) {
        if (MappingEnvironment.reobf() || MappingEnvironment.DISABLE_PLUGIN_REMAPPING) {
            return parent;
        }
        return ReflectionRemapper.VISITOR_FACTORY.createVisitor(parent);
    }
    
    public static byte[] processClass(final byte[] bytes) {
        if (MappingEnvironment.DISABLE_PLUGIN_REMAPPING) {
            return bytes;
        }
        final ClassReader classReader = new ClassReader(bytes);
        final ClassWriter classWriter = new ClassWriter(classReader, 0);
        classReader.accept(visitor(classWriter), 0);
        return classWriter.toByteArray();
    }
    
    private static void setupProxy() {
        try {
            final byte[] bytes = ProxyGenerator.generateProxy(PaperReflection.class, ReflectionRemapper.PAPER_REFLECTION_HOLDER_DESC);
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            final Class<?> generated = lookup.defineClass(bytes);
            final Method init = generated.getDeclaredMethod("init", PaperReflection.class);
            init.invoke(null, new PaperReflection());
        }
        catch (final ReflectiveOperationException ex) {
            throw new RuntimeException(ex);
        }
    }
    
    static {
        PAPER_REFLECTION_HOLDER_DESC = "io.papermc.paper.pluginremap.reflect.PaperReflectionHolder".replace('.', '/');
        VISITOR_FACTORY = RewriteRuleVisitorFactory.create(589824, chain -> chain.then(new BaseReflectionRules("io.papermc.paper.pluginremap.reflect.PaperReflectionHolder").rules()).then(DefineClassRule.create(ReflectionRemapper.PAPER_REFLECTION_HOLDER_DESC, true)), ClassInfoProvider.basic());
        if (!MappingEnvironment.reobf()) {
            setupProxy();
        }
    }
}
