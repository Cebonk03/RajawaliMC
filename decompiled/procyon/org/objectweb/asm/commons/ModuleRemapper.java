// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm.commons;

import org.objectweb.asm.ModuleVisitor;

public class ModuleRemapper extends ModuleVisitor
{
    protected final Remapper remapper;
    
    public ModuleRemapper(final ModuleVisitor moduleVisitor, final Remapper remapper) {
        this(589824, moduleVisitor, remapper);
    }
    
    protected ModuleRemapper(final int api, final ModuleVisitor moduleVisitor, final Remapper remapper) {
        super(api, moduleVisitor);
        this.remapper = remapper;
    }
    
    @Override
    public void visitMainClass(final String mainClass) {
        super.visitMainClass(this.remapper.mapType(mainClass));
    }
    
    @Override
    public void visitPackage(final String packaze) {
        super.visitPackage(this.remapper.mapPackageName(packaze));
    }
    
    @Override
    public void visitRequire(final String module, final int access, final String version) {
        super.visitRequire(this.remapper.mapModuleName(module), access, version);
    }
    
    @Override
    public void visitExport(final String packaze, final int access, final String... modules) {
        String[] remappedModules = null;
        if (modules != null) {
            remappedModules = new String[modules.length];
            for (int i = 0; i < modules.length; ++i) {
                remappedModules[i] = this.remapper.mapModuleName(modules[i]);
            }
        }
        super.visitExport(this.remapper.mapPackageName(packaze), access, remappedModules);
    }
    
    @Override
    public void visitOpen(final String packaze, final int access, final String... modules) {
        String[] remappedModules = null;
        if (modules != null) {
            remappedModules = new String[modules.length];
            for (int i = 0; i < modules.length; ++i) {
                remappedModules[i] = this.remapper.mapModuleName(modules[i]);
            }
        }
        super.visitOpen(this.remapper.mapPackageName(packaze), access, remappedModules);
    }
    
    @Override
    public void visitUse(final String service) {
        super.visitUse(this.remapper.mapType(service));
    }
    
    @Override
    public void visitProvide(final String service, final String... providers) {
        final String[] remappedProviders = new String[providers.length];
        for (int i = 0; i < providers.length; ++i) {
            remappedProviders[i] = this.remapper.mapType(providers[i]);
        }
        super.visitProvide(this.remapper.mapType(service), remappedProviders);
    }
}
