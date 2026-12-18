// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.rolling.action;

import java.nio.file.FileVisitor;
import java.util.List;
import java.nio.file.Path;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.lookup.StrSubstitutor;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "PosixViewAttribute", category = "Core", printObject = true)
public class PosixViewAttributeAction extends AbstractPathAction
{
    private final Set<PosixFilePermission> filePermissions;
    private final String fileOwner;
    private final String fileGroup;
    
    private PosixViewAttributeAction(final String basePath, final boolean followSymbolicLinks, final int maxDepth, final PathCondition[] pathConditions, final StrSubstitutor subst, final Set<PosixFilePermission> filePermissions, final String fileOwner, final String fileGroup) {
        super(basePath, followSymbolicLinks, maxDepth, pathConditions, subst);
        this.filePermissions = filePermissions;
        this.fileOwner = fileOwner;
        this.fileGroup = fileGroup;
    }
    
    @PluginBuilderFactory
    public static PosixViewAttributeAction.Builder newBuilder() {
        return new PosixViewAttributeAction.Builder();
    }
    
    @Override
    protected FileVisitor<Path> createFileVisitor(final Path basePath, final List<PathCondition> conditions) {
        return (FileVisitor<Path>)new PosixViewAttributeAction.PosixViewAttributeAction$1(this, (List)conditions, basePath);
    }
    
    public Set<PosixFilePermission> getFilePermissions() {
        return this.filePermissions;
    }
    
    public String getFileOwner() {
        return this.fileOwner;
    }
    
    public String getFileGroup() {
        return this.fileGroup;
    }
    
    @Override
    public String toString() {
        return "PosixViewAttributeAction [filePermissions=" + this.filePermissions + ", fileOwner=" + this.fileOwner + ", fileGroup=" + this.fileGroup + ", getBasePath()=" + this.getBasePath() + ", getMaxDepth()=" + this.getMaxDepth() + ", getPathConditions()=" + this.getPathConditions() + "]";
    }
}
