// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import org.eclipse.aether.util.StringDigestUtil;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;

public class HashingNameMapper implements NameMapper
{
    private static final String CONFIG_PROP_DEPTH = "aether.syncContext.named.hashing.depth";
    private final NameMapper delegate;
    
    public HashingNameMapper(final NameMapper delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }
    
    @Override
    public boolean isFileSystemFriendly() {
        return true;
    }
    
    @Override
    public Collection<String> nameLocks(final RepositorySystemSession session, final Collection<? extends Artifact> artifacts, final Collection<? extends Metadata> metadatas) {
        final int depth = ConfigUtils.getInteger(session, 2, "aether.syncContext.named.hashing.depth");
        if (depth < 0 || depth > 4) {
            throw new IllegalArgumentException("allowed depth value is between 0 and 4 (inclusive)");
        }
        return this.delegate.nameLocks(session, artifacts, metadatas).stream().map(n -> this.hashName(n, depth)).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
    }
    
    private String hashName(final String name, final int depth) {
        final String hashedName = StringDigestUtil.sha1(name);
        if (depth == 0) {
            return hashedName;
        }
        final StringBuilder prefix = new StringBuilder("");
        for (int i = 0; i < hashedName.length() && i / 2 < depth; i += 2) {
            prefix.append(hashedName, i, i + 2).append("/");
        }
        return prefix.append(hashedName).toString();
    }
}
