package org.eclipse.aether.resolution;

import java.util.Collections;
import java.util.List;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.repository.LocalArtifactResult;
import org.eclipse.aether.transfer.ArtifactFilteredOutException;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import org.eclipse.aether.transfer.RepositoryOfflineException;

public class ArtifactResolutionException extends RepositoryException {
   private final transient List<ArtifactResult> results;

   public ArtifactResolutionException(List<ArtifactResult> results) {
      super(getMessage(results), getCause(results));
      this.results = results != null ? results : Collections.emptyList();
   }

   public ArtifactResolutionException(List<ArtifactResult> results, String message) {
      super(message, getCause(results));
      this.results = results != null ? results : Collections.emptyList();
   }

   public ArtifactResolutionException(List<ArtifactResult> results, String message, Throwable cause) {
      super(message, cause);
      this.results = results != null ? results : Collections.emptyList();
   }

   public List<ArtifactResult> getResults() {
      return this.results;
   }

   public ArtifactResult getResult() {
      return this.results != null && !this.results.isEmpty() ? this.results.get(0) : null;
   }

   private static String getMessage(List<? extends ArtifactResult> results) {
      StringBuilder buffer = new StringBuilder(256);
      buffer.append("The following artifacts could not be resolved: ");
      String sep = "";

      for (ArtifactResult result : results) {
         if (!result.isResolved()) {
            buffer.append(sep);
            buffer.append(result.getRequest().getArtifact());
            LocalArtifactResult localResult = result.getLocalArtifactResult();
            if (localResult != null) {
               buffer.append(" (");
               if (localResult.getFile() != null) {
                  buffer.append("present");
                  if (!localResult.isAvailable()) {
                     buffer.append(", but unavailable");
                  }
               } else {
                  buffer.append("absent");
               }

               buffer.append(")");
            }

            sep = ", ";
         }
      }

      Throwable cause = getCause(results);
      if (cause != null) {
         buffer.append(": ").append(cause.getMessage());
      }

      return buffer.toString();
   }

   private static Throwable getCause(List<? extends ArtifactResult> results) {
      for (ArtifactResult result : results) {
         if (!result.isResolved()) {
            Throwable notFound = null;
            Throwable offline = null;

            for (Throwable t : result.getExceptions()) {
               if (!(t instanceof ArtifactNotFoundException)) {
                  return t;
               }

               if (notFound == null || notFound instanceof ArtifactFilteredOutException) {
                  notFound = t;
               }

               if (offline == null && t.getCause() instanceof RepositoryOfflineException) {
                  offline = t;
               }
            }

            if (offline != null) {
               return offline;
            }

            if (notFound != null) {
               return notFound;
            }
         }
      }

      return null;
   }
}
