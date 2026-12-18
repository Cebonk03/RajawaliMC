package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.util.StringDigestUtil;

public class HashingNameMapper implements NameMapper {
   private static final String CONFIG_PROP_DEPTH = "aether.syncContext.named.hashing.depth";
   private final NameMapper delegate;

   public HashingNameMapper(NameMapper delegate) {
      this.delegate = Objects.requireNonNull(delegate);
   }

   @Override
   public boolean isFileSystemFriendly() {
      return true;
   }

   @Override
   public Collection<String> nameLocks(RepositorySystemSession session, Collection<? extends Artifact> artifacts, Collection<? extends Metadata> metadatas) {
      int depth = ConfigUtils.getInteger(session, 2, "aether.syncContext.named.hashing.depth");
      if (depth >= 0 && depth <= 4) {
         return this.delegate.nameLocks(session, artifacts, metadatas).stream().map(n -> this.hashName(n, depth)).collect(Collectors.toList());
      } else {
         throw new IllegalArgumentException("allowed depth value is between 0 and 4 (inclusive)");
      }
   }

   private String hashName(String name, int depth) {
      String hashedName = StringDigestUtil.sha1(name);
      if (depth == 0) {
         return hashedName;
      }

      StringBuilder prefix = new StringBuilder("");

      for (int i = 0; i < hashedName.length() && i / 2 < depth; i += 2) {
         prefix.append(hashedName, i, i + 2).append("/");
      }

      return prefix.append(hashedName).toString();
   }
}
