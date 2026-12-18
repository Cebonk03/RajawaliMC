// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import java.nio.file.Path;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.eclipse.aether.util.DirectoryUtils;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;

public class BasedirNameMapper implements NameMapper
{
    private static final String CONFIG_PROP_LOCKS_DIR = "aether.syncContext.named.basedir.locksDir";
    private final NameMapper delegate;
    
    public BasedirNameMapper(final NameMapper delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }
    
    @Override
    public boolean isFileSystemFriendly() {
        return this.delegate.isFileSystemFriendly();
    }
    
    @Override
    public Collection<String> nameLocks(final RepositorySystemSession session, final Collection<? extends Artifact> artifacts, final Collection<? extends Metadata> metadatas) {
        try {
            final Path basedir = DirectoryUtils.resolveDirectory(session, ".locks", "aether.syncContext.named.basedir.locksDir", false);
            return this.delegate.nameLocks(session, artifacts, metadatas).stream().map(name -> basedir.resolve(name).toAbsolutePath().toString()).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
        }
        catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
