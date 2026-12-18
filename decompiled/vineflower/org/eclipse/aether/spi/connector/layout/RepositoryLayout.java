package org.eclipse.aether.spi.connector.layout;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactory;

public interface RepositoryLayout {
   List<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories();

   boolean hasChecksums(Artifact var1);

   URI getLocation(Artifact var1, boolean var2);

   URI getLocation(Metadata var1, boolean var2);

   List<RepositoryLayout.ChecksumLocation> getChecksumLocations(Artifact var1, boolean var2, URI var3);

   List<RepositoryLayout.ChecksumLocation> getChecksumLocations(Metadata var1, boolean var2, URI var3);

   final class ChecksumLocation {
      private final URI location;
      private final ChecksumAlgorithmFactory checksumAlgorithmFactory;

      public ChecksumLocation(URI location, ChecksumAlgorithmFactory checksumAlgorithmFactory) {
         verify(location, checksumAlgorithmFactory);
         this.location = location;
         this.checksumAlgorithmFactory = checksumAlgorithmFactory;
      }

      public static RepositoryLayout.ChecksumLocation forLocation(URI location, ChecksumAlgorithmFactory checksumAlgorithmFactory) {
         verify(location, checksumAlgorithmFactory);
         if (location.getRawQuery() != null) {
            throw new IllegalArgumentException("resource location must not have query parameters: " + location);
         } else if (location.getRawFragment() != null) {
            throw new IllegalArgumentException("resource location must not have a fragment: " + location);
         } else {
            return new RepositoryLayout.ChecksumLocation(URI.create(location + "." + checksumAlgorithmFactory.getFileExtension()), checksumAlgorithmFactory);
         }
      }

      private static void verify(URI location, ChecksumAlgorithmFactory checksumAlgorithmFactory) {
         Objects.requireNonNull(location, "checksum location cannot be null");
         if (location.isAbsolute()) {
            throw new IllegalArgumentException("checksum location must be relative");
         }

         Objects.requireNonNull(checksumAlgorithmFactory, "checksum algorithm factory cannot be null");
      }

      public ChecksumAlgorithmFactory getChecksumAlgorithmFactory() {
         return this.checksumAlgorithmFactory;
      }

      public URI getLocation() {
         return this.location;
      }

      @Override
      public String toString() {
         return this.location + " (" + this.checksumAlgorithmFactory.getName() + ")";
      }
   }
}
