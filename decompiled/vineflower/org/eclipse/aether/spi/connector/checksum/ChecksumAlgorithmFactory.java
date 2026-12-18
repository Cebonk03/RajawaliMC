package org.eclipse.aether.spi.connector.checksum;

public interface ChecksumAlgorithmFactory {
   String getName();

   String getFileExtension();

   ChecksumAlgorithm getAlgorithm();
}
