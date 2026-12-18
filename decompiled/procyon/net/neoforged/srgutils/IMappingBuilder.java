// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

public interface IMappingBuilder
{
    default IMappingBuilder create(final String... names) {
        return new NamedMappingFile((names == null || names.length == 0) ? new String[] { "left", "right" } : names);
    }
    
    IPackage addPackage(final String... p0);
    
    IClass addClass(final String... p0);
    
    INamedMappingFile build();
    
    public interface IParameter
    {
        IParameter meta(final String p0, final String p1);
        
        IMethod build();
    }
    
    public interface IMethod
    {
        IParameter parameter(final int p0, final String... p1);
        
        IMethod meta(final String p0, final String p1);
        
        IClass build();
    }
    
    public interface IClass
    {
        IField field(final String... p0);
        
        IMethod method(final String p0, final String... p1);
        
        IClass meta(final String p0, final String p1);
        
        IMappingBuilder build();
    }
    
    public interface IField
    {
        IField descriptor(final String p0);
        
        IField meta(final String p0, final String p1);
        
        IClass build();
    }
    
    public interface IPackage
    {
        IPackage meta(final String p0, final String p1);
        
        IMappingBuilder build();
    }
}
