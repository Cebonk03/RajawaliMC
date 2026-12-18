package org.eclipse.aether.spi.connector.checksum;

import java.util.Collection;
import java.util.List;

public interface ChecksumAlgorithmFactorySelector {
   ChecksumAlgorithmFactory select(String var1);

   List<ChecksumAlgorithmFactory> selectList(Collection<String> var1);

   Collection<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories();

   boolean isChecksumExtension(String var1);
}
