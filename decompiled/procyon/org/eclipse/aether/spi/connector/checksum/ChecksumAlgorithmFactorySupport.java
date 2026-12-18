// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

import java.util.Objects;

public abstract class ChecksumAlgorithmFactorySupport implements ChecksumAlgorithmFactory
{
    private final String name;
    private final String fileExtension;
    
    public ChecksumAlgorithmFactorySupport(final String name, final String fileExtension) {
        this.name = Objects.requireNonNull(name);
        this.fileExtension = Objects.requireNonNull(fileExtension);
    }
    
    @Override
    public String getName() {
        return this.name;
    }
    
    @Override
    public String getFileExtension() {
        return this.fileExtension;
    }
}
