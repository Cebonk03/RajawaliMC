// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm;

import org.objectweb.asm.ClassVisitor;
import io.papermc.asm.rules.RewriteRule;

public abstract class AbstractRewriteRuleVisitorFactory implements RewriteRuleVisitorFactory
{
    private final int api;
    private volatile RewriteRule rule;
    private final ClassInfoProvider classInfoProvider;
    
    protected AbstractRewriteRuleVisitorFactory(final int api, final ClassInfoProvider classInfoProvider) {
        this.api = api;
        this.classInfoProvider = classInfoProvider;
    }
    
    protected abstract RewriteRule createRule();
    
    @Override
    public ClassVisitor createVisitor(final ClassVisitor parent) {
        final MutableProcessingContext context = new MutableProcessingContext();
        final ClassVisitor ruleVisitor = this.rule().createVisitor(this.api, parent, context);
        return new ContextFillerVisitor(this.api, ruleVisitor, context);
    }
    
    protected final RewriteRule rule() {
        RewriteRule rule = this.rule;
        if (rule != null) {
            return rule;
        }
        synchronized (this) {
            rule = this.rule;
            if (rule == null) {
                rule = this.createRule();
                this.rule = rule;
            }
        }
        return rule;
    }
    
    private final class MutableProcessingContext implements ClassProcessingContext
    {
        private static final String NULL = "null";
        private String name;
        private String superName;
        
        private MutableProcessingContext() {
            this.name = null;
            this.superName = "null";
        }
        
        @Override
        public ClassInfoProvider classInfoProvider() {
            return AbstractRewriteRuleVisitorFactory.this.classInfoProvider;
        }
        
        @Override
        public String processingClassName() {
            if (this.name == null) {
                throw new IllegalStateException("processingClassName is only available after the class header is visited.");
            }
            return this.name;
        }
        
        @Override
        public String processingClassSuperClassName() {
            if (this.superName == "null") {
                throw new IllegalStateException("processingClassSuperClassName is only available after the class header is visited.");
            }
            return this.superName;
        }
    }
    
    private static final class ContextFillerVisitor extends ClassVisitor
    {
        private final MutableProcessingContext context;
        
        private ContextFillerVisitor(final int api, final ClassVisitor classVisitor, final MutableProcessingContext context) {
            super(api, classVisitor);
            this.context = context;
        }
        
        @Override
        public void visit(final int version, final int access, final String name, final String signature, final String superName, final String[] interfaces) {
            super.visit(version, access, name, signature, superName, interfaces);
            this.context.name = name;
            this.context.superName = superName;
        }
    }
}
