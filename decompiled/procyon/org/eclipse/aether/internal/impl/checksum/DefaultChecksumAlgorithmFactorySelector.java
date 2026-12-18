// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.checksum;

import java.util.Collections;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import javax.inject.Inject;
import java.util.Objects;
import java.util.HashMap;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactory;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactorySelector;

@Singleton
@Named
public class DefaultChecksumAlgorithmFactorySelector implements ChecksumAlgorithmFactorySelector
{
    private final Map<String, ChecksumAlgorithmFactory> factories;
    
    @Deprecated
    public DefaultChecksumAlgorithmFactorySelector() {
        (this.factories = new HashMap<String, ChecksumAlgorithmFactory>()).put("SHA-512", new Sha512ChecksumAlgorithmFactory());
        this.factories.put("SHA-256", new Sha256ChecksumAlgorithmFactory());
        this.factories.put("SHA-1", new Sha1ChecksumAlgorithmFactory());
        this.factories.put("MD5", new Md5ChecksumAlgorithmFactory());
    }
    
    @Inject
    public DefaultChecksumAlgorithmFactorySelector(final Map<String, ChecksumAlgorithmFactory> factories) {
        this.factories = Objects.requireNonNull(factories);
    }
    
    @Override
    public ChecksumAlgorithmFactory select(final String algorithmName) {
        Objects.requireNonNull(algorithmName, "algorithmMame must not be null");
        final ChecksumAlgorithmFactory factory = this.factories.get(algorithmName);
        if (factory == null) {
            throw new IllegalArgumentException(String.format("Unsupported checksum algorithm %s, supported ones are %s", algorithmName, this.getChecksumAlgorithmFactories().stream().map((Function<? super ChecksumAlgorithmFactory, ?>)ChecksumAlgorithmFactory::getName).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList())));
        }
        return factory;
    }
    
    @Override
    public List<ChecksumAlgorithmFactory> selectList(final Collection<String> algorithmNames) {
        return algorithmNames.stream().map((Function<? super String, ?>)this::select).collect((Collector<? super Object, ?, List<ChecksumAlgorithmFactory>>)Collectors.toList());
    }
    
    @Override
    public Collection<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories() {
        return Collections.unmodifiableCollection((Collection<? extends ChecksumAlgorithmFactory>)this.factories.values());
    }
    
    @Override
    public boolean isChecksumExtension(final String extension) {
        Objects.requireNonNull(extension);
        if (extension.contains(".")) {
            return this.factories.values().stream().anyMatch(a -> extension.endsWith("." + a.getFileExtension()));
        }
        return this.factories.values().stream().anyMatch(a -> extension.equals(a.getFileExtension()));
    }
}
