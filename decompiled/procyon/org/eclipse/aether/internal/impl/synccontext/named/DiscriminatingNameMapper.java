// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import org.slf4j.LoggerFactory;
import java.io.File;
import org.eclipse.aether.util.StringDigestUtil;
import org.eclipse.aether.util.ConfigUtils;
import java.net.UnknownHostException;
import java.net.InetAddress;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.slf4j.Logger;

public class DiscriminatingNameMapper implements NameMapper
{
    private static final String CONFIG_PROP_DISCRIMINATOR = "aether.syncContext.named.discriminating.discriminator";
    private static final String CONFIG_PROP_HOSTNAME = "aether.syncContext.named.discriminating.hostname";
    private static final String DEFAULT_DISCRIMINATOR_DIGEST = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
    private static final String DEFAULT_HOSTNAME = "localhost";
    private static final Logger LOGGER;
    private final NameMapper delegate;
    private final String hostname;
    
    public DiscriminatingNameMapper(final NameMapper delegate) {
        this.delegate = Objects.requireNonNull(delegate);
        this.hostname = this.getHostname();
    }
    
    @Override
    public boolean isFileSystemFriendly() {
        return false;
    }
    
    @Override
    public Collection<String> nameLocks(final RepositorySystemSession session, final Collection<? extends Artifact> artifacts, final Collection<? extends Metadata> metadatas) {
        final String discriminator = this.createDiscriminator(session);
        return this.delegate.nameLocks(session, artifacts, metadatas).stream().map(s -> discriminator + ":" + s).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
    }
    
    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        }
        catch (final UnknownHostException e) {
            DiscriminatingNameMapper.LOGGER.warn("Failed to get hostname, using '{}'", "localhost", e);
            return "localhost";
        }
    }
    
    private String createDiscriminator(final RepositorySystemSession session) {
        String discriminator = ConfigUtils.getString(session, null, "aether.syncContext.named.discriminating.discriminator");
        if (discriminator == null || discriminator.isEmpty()) {
            final String hostname = ConfigUtils.getString(session, this.hostname, "aether.syncContext.named.discriminating.hostname");
            final File basedir = session.getLocalRepository().getBasedir();
            discriminator = hostname + ":" + basedir;
            try {
                return StringDigestUtil.sha1(discriminator);
            }
            catch (final Exception e) {
                DiscriminatingNameMapper.LOGGER.warn("Failed to calculate discriminator digest, using '{}'", "da39a3ee5e6b4b0d3255bfef95601890afd80709", e);
                return "da39a3ee5e6b4b0d3255bfef95601890afd80709";
            }
        }
        return discriminator;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DiscriminatingNameMapper.class);
    }
}
