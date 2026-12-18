package org.eclipse.aether.spi.connector.checksum;

import java.nio.ByteBuffer;

public interface ChecksumAlgorithm {
   void update(ByteBuffer var1);

   String checksum();
}
