package org.eclipse.aether.transport.http;

import java.util.Collections;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.http.Header;
import org.apache.http.HttpResponse;

@Singleton
@Named("nexus2")
public class Nexus2ChecksumExtractor extends ChecksumExtractor {
   public static final String NAME = "nexus2";

   @Override
   public Map<String, String> extractChecksums(HttpResponse response) {
      Header header = response.getFirstHeader("ETag");
      String etag = header != null ? header.getValue() : null;
      if (etag != null) {
         int start = etag.indexOf("SHA1{");
         int end = etag.indexOf("}", start + 5);
         if (start >= 0 && end > start) {
            return Collections.singletonMap("SHA-1", etag.substring(start + 5, end));
         }
      }

      return null;
   }
}
