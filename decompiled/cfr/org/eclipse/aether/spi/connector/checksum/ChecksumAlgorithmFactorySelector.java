/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.checksum;

import java.util.Collection;
import java.util.List;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactory;

public interface ChecksumAlgorithmFactorySelector {
    public ChecksumAlgorithmFactory select(String var1);

    public List<ChecksumAlgorithmFactory> selectList(Collection<String> var1);

    public Collection<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories();

    public boolean isChecksumExtension(String var1);
}

