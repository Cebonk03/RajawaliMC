// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm.commons;

import java.util.ArrayList;
import org.objectweb.asm.signature.SignatureVisitor;

public class SignatureRemapper extends SignatureVisitor
{
    private final SignatureVisitor signatureVisitor;
    private final Remapper remapper;
    private ArrayList<String> classNames;
    
    public SignatureRemapper(final SignatureVisitor signatureVisitor, final Remapper remapper) {
        this(589824, signatureVisitor, remapper);
    }
    
    protected SignatureRemapper(final int api, final SignatureVisitor signatureVisitor, final Remapper remapper) {
        super(api);
        this.classNames = new ArrayList<String>();
        this.signatureVisitor = signatureVisitor;
        this.remapper = remapper;
    }
    
    @Override
    public void visitClassType(final String name) {
        this.classNames.add(name);
        this.signatureVisitor.visitClassType(this.remapper.mapType(name));
    }
    
    @Override
    public void visitInnerClassType(final String name) {
        final String outerClassName = this.classNames.remove(this.classNames.size() - 1);
        final String className = stringConcat$0(outerClassName, name);
        this.classNames.add(className);
        final String remappedOuter = stringConcat$1(this.remapper.mapType(outerClassName));
        final String remappedName = this.remapper.mapType(className);
        final int index = remappedName.startsWith(remappedOuter) ? remappedOuter.length() : (remappedName.lastIndexOf(36) + 1);
        this.signatureVisitor.visitInnerClassType(remappedName.substring(index));
    }
    
    private static /* synthetic */ String stringConcat$0(final String str, final String str2) {
        return str + "$" + str2;
    }
    
    private static /* synthetic */ String stringConcat$1(final String str) {
        return str + "$";
    }
    
    @Override
    public void visitFormalTypeParameter(final String name) {
        this.signatureVisitor.visitFormalTypeParameter(name);
    }
    
    @Override
    public void visitTypeVariable(final String name) {
        this.signatureVisitor.visitTypeVariable(name);
    }
    
    @Override
    public SignatureVisitor visitArrayType() {
        this.signatureVisitor.visitArrayType();
        return this;
    }
    
    @Override
    public void visitBaseType(final char descriptor) {
        this.signatureVisitor.visitBaseType(descriptor);
    }
    
    @Override
    public SignatureVisitor visitClassBound() {
        this.signatureVisitor.visitClassBound();
        return this;
    }
    
    @Override
    public SignatureVisitor visitExceptionType() {
        this.signatureVisitor.visitExceptionType();
        return this;
    }
    
    @Override
    public SignatureVisitor visitInterface() {
        this.signatureVisitor.visitInterface();
        return this;
    }
    
    @Override
    public SignatureVisitor visitInterfaceBound() {
        this.signatureVisitor.visitInterfaceBound();
        return this;
    }
    
    @Override
    public SignatureVisitor visitParameterType() {
        this.signatureVisitor.visitParameterType();
        return this;
    }
    
    @Override
    public SignatureVisitor visitReturnType() {
        this.signatureVisitor.visitReturnType();
        return this;
    }
    
    @Override
    public SignatureVisitor visitSuperclass() {
        this.signatureVisitor.visitSuperclass();
        return this;
    }
    
    @Override
    public void visitTypeArgument() {
        this.signatureVisitor.visitTypeArgument();
    }
    
    @Override
    public SignatureVisitor visitTypeArgument(final char wildcard) {
        this.signatureVisitor.visitTypeArgument(wildcard);
        return this;
    }
    
    @Override
    public void visitEnd() {
        this.signatureVisitor.visitEnd();
        this.classNames.remove(this.classNames.size() - 1);
    }
}
