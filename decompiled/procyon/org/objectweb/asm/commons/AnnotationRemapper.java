// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm.commons;

import org.objectweb.asm.AnnotationVisitor;

public class AnnotationRemapper extends AnnotationVisitor
{
    protected final String descriptor;
    protected final Remapper remapper;
    
    @Deprecated
    public AnnotationRemapper(final AnnotationVisitor annotationVisitor, final Remapper remapper) {
        this(null, annotationVisitor, remapper);
    }
    
    public AnnotationRemapper(final String descriptor, final AnnotationVisitor annotationVisitor, final Remapper remapper) {
        this(589824, descriptor, annotationVisitor, remapper);
    }
    
    @Deprecated
    protected AnnotationRemapper(final int api, final AnnotationVisitor annotationVisitor, final Remapper remapper) {
        this(api, null, annotationVisitor, remapper);
    }
    
    protected AnnotationRemapper(final int api, final String descriptor, final AnnotationVisitor annotationVisitor, final Remapper remapper) {
        super(api, annotationVisitor);
        this.descriptor = descriptor;
        this.remapper = remapper;
    }
    
    @Override
    public void visit(final String name, final Object value) {
        super.visit(this.mapAnnotationAttributeName(name), this.remapper.mapValue(value));
    }
    
    @Override
    public void visitEnum(final String name, final String descriptor, final String value) {
        super.visitEnum(this.mapAnnotationAttributeName(name), this.remapper.mapDesc(descriptor), value);
    }
    
    @Override
    public AnnotationVisitor visitAnnotation(final String name, final String descriptor) {
        final AnnotationVisitor annotationVisitor = super.visitAnnotation(this.mapAnnotationAttributeName(name), this.remapper.mapDesc(descriptor));
        if (annotationVisitor == null) {
            return null;
        }
        return (annotationVisitor == this.av) ? this : this.createAnnotationRemapper(descriptor, annotationVisitor);
    }
    
    @Override
    public AnnotationVisitor visitArray(final String name) {
        final AnnotationVisitor annotationVisitor = super.visitArray(this.mapAnnotationAttributeName(name));
        if (annotationVisitor == null) {
            return null;
        }
        return (annotationVisitor == this.av) ? this : this.createAnnotationRemapper(null, annotationVisitor);
    }
    
    @Deprecated
    protected AnnotationVisitor createAnnotationRemapper(final AnnotationVisitor annotationVisitor) {
        return new AnnotationRemapper(this.api, null, annotationVisitor, this.remapper);
    }
    
    protected AnnotationVisitor createAnnotationRemapper(final String descriptor, final AnnotationVisitor annotationVisitor) {
        return new AnnotationRemapper(this.api, descriptor, annotationVisitor, this.remapper).orDeprecatedValue(this.createAnnotationRemapper(annotationVisitor));
    }
    
    final AnnotationVisitor orDeprecatedValue(final AnnotationVisitor deprecatedAnnotationVisitor) {
        if (deprecatedAnnotationVisitor.getClass() == this.getClass()) {
            final AnnotationRemapper deprecatedAnnotationRemapper = (AnnotationRemapper)deprecatedAnnotationVisitor;
            if (deprecatedAnnotationRemapper.api == this.api && deprecatedAnnotationRemapper.av == this.av && deprecatedAnnotationRemapper.remapper == this.remapper) {
                return this;
            }
        }
        return deprecatedAnnotationVisitor;
    }
    
    private String mapAnnotationAttributeName(final String name) {
        if (this.descriptor == null) {
            return name;
        }
        return this.remapper.mapAnnotationAttributeName(this.descriptor, name);
    }
}
