// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactory;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Set;
import java.util.Collection;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.transfer.NoRepositoryLayoutException;
import org.eclipse.aether.spi.connector.layout.RepositoryLayout;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Inject;
import java.util.Objects;
import org.eclipse.aether.internal.impl.checksum.DefaultChecksumAlgorithmFactorySelector;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactorySelector;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutFactory;

@Singleton
@Named("maven2")
public final class Maven2RepositoryLayoutFactory implements RepositoryLayoutFactory
{
    public static final String NAME = "maven2";
    public static final String CONFIG_PROP_CHECKSUMS_ALGORITHMS = "aether.checksums.algorithms";
    private static final String DEFAULT_CHECKSUMS_ALGORITHMS = "SHA-1,MD5";
    public static final String CONFIG_PROP_OMIT_CHECKSUMS_FOR_EXTENSIONS = "aether.checksums.omitChecksumsForExtensions";
    private static final String DEFAULT_OMIT_CHECKSUMS_FOR_EXTENSIONS = ".asc,.sigstore";
    private float priority;
    private final ChecksumAlgorithmFactorySelector checksumAlgorithmFactorySelector;
    
    @Override
    public float getPriority() {
        return this.priority;
    }
    
    @Deprecated
    public Maven2RepositoryLayoutFactory() {
        this(new DefaultChecksumAlgorithmFactorySelector());
    }
    
    @Inject
    public Maven2RepositoryLayoutFactory(final ChecksumAlgorithmFactorySelector checksumAlgorithmFactorySelector) {
        this.checksumAlgorithmFactorySelector = Objects.requireNonNull(checksumAlgorithmFactorySelector);
    }
    
    public Maven2RepositoryLayoutFactory setPriority(final float priority) {
        this.priority = priority;
        return this;
    }
    
    @Override
    public RepositoryLayout newInstance(final RepositorySystemSession session, final RemoteRepository repository) throws NoRepositoryLayoutException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        if (!"default".equals(repository.getContentType())) {
            throw new NoRepositoryLayoutException(repository);
        }
        final List<ChecksumAlgorithmFactory> checksumsAlgorithms = this.checksumAlgorithmFactorySelector.selectList(ConfigUtils.parseCommaSeparatedUniqueNames(ConfigUtils.getString(session, "SHA-1,MD5", "aether.checksums.algorithms." + repository.getId(), "aether.checksums.algorithms")));
        final Set<String> omitChecksumsForExtensions = Arrays.stream(ConfigUtils.getString(session, ".asc,.sigstore", "aether.checksums.omitChecksumsForExtensions").split(",")).filter(s -> s != null && !s.trim().isEmpty()).collect((Collector<? super String, ?, Set<String>>)Collectors.toSet());
        if (omitChecksumsForExtensions.stream().anyMatch(s -> !s.startsWith("."))) {
            throw new IllegalArgumentException(String.format("The configuration %s contains illegal values: %s (all entries must start with '.' (dot))", "aether.checksums.omitChecksumsForExtensions", omitChecksumsForExtensions));
        }
        return (RepositoryLayout)new Maven2RepositoryLayoutFactory.Maven2RepositoryLayout(this.checksumAlgorithmFactorySelector, (List)checksumsAlgorithms, (Set)omitChecksumsForExtensions, (Maven2RepositoryLayoutFactory.Maven2RepositoryLayoutFactory$1)null);
    }
}
