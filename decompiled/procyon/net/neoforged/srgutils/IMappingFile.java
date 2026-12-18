// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

import java.util.Map;
import javax.annotation.Nullable;
import java.util.Locale;
import java.nio.file.Path;
import java.util.Collection;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.File;

public interface IMappingFile
{
    default IMappingFile load(final File path) throws IOException {
        try (final InputStream in = new FileInputStream(path)) {
            return load(in);
        }
    }
    
    default IMappingFile load(final InputStream in) throws IOException {
        return InternalUtils.load(in);
    }
    
    Collection<? extends IPackage> getPackages();
    
    IPackage getPackage(final String p0);
    
    Collection<? extends IClass> getClasses();
    
    IClass getClass(final String p0);
    
    String remapPackage(final String p0);
    
    String remapClass(final String p0);
    
    String remapDescriptor(final String p0);
    
    void write(final Path p0, final Format p1, final boolean p2) throws IOException;
    
    IMappingFile reverse();
    
    IMappingFile rename(final IRenamer p0);
    
    IMappingFile chain(final IMappingFile p0);
    
    IMappingFile merge(final IMappingFile p0);
    
    public enum Format
    {
        SRG(false, false, false), 
        XSRG(false, true, false), 
        CSRG(false, false, false), 
        TSRG(true, false, false), 
        TSRG2(true, true, true), 
        PG(true, true, false), 
        TINY1(false, true, true), 
        TINY(true, true, false);
        
        private final boolean ordered;
        private final boolean hasFieldTypes;
        private final boolean hasNames;
        
        private Format(final boolean ordered, final boolean hasFieldTypes, final boolean hasNames) {
            this.ordered = ordered;
            this.hasFieldTypes = hasFieldTypes;
            this.hasNames = hasNames;
        }
        
        public boolean isOrdered() {
            return this.ordered;
        }
        
        public boolean hasFieldTypes() {
            return this.hasFieldTypes;
        }
        
        public boolean hasNames() {
            return this.hasNames;
        }
        
        public static Format get(String name) {
            name = name.toUpperCase(Locale.ENGLISH);
            for (final Format value : values()) {
                if (value.name().equals(name)) {
                    return value;
                }
            }
            return null;
        }
    }
    
    public interface IParameter extends IOwnedNode<IMethod>
    {
        int getIndex();
    }
    
    public interface IOwnedNode<T> extends INode
    {
        T getParent();
    }
    
    public interface INode
    {
        String getOriginal();
        
        String getMapped();
        
        @Nullable
        String write(final Format p0, final boolean p1);
        
        Map<String, String> getMetadata();
    }
    
    public interface IMethod extends IOwnedNode<IClass>
    {
        String getDescriptor();
        
        String getMappedDescriptor();
        
        Collection<? extends IParameter> getParameters();
        
        String remapParameter(final int p0, final String p1);
        
        @Nullable
        IParameter getParameter(final int p0);
    }
    
    public interface IClass extends INode
    {
        Collection<? extends IField> getFields();
        
        Collection<? extends IMethod> getMethods();
        
        String remapField(final String p0);
        
        String remapMethod(final String p0, final String p1);
        
        @Nullable
        IField getField(final String p0);
        
        @Nullable
        IMethod getMethod(final String p0, final String p1);
    }
    
    public interface IField extends IOwnedNode<IClass>
    {
        @Nullable
        String getDescriptor();
        
        @Nullable
        String getMappedDescriptor();
    }
    
    public interface IPackage extends INode
    {
    }
}
