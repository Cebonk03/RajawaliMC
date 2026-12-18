package org.apache.maven.model.interpolation;

import java.util.Properties;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.building.ModelBuildingRequest;

@Named
@Singleton
public class DefaultModelVersionProcessor implements ModelVersionProcessor {
   private static final String SHA1_PROPERTY = "sha1";
   private static final String CHANGELIST_PROPERTY = "changelist";
   private static final String REVISION_PROPERTY = "revision";

   @Override
   public boolean isValidProperty(String property) {
      return "revision".equals(property) || "changelist".equals(property) || "sha1".equals(property);
   }

   @Override
   public void overwriteModelProperties(Properties modelProperties, ModelBuildingRequest request) {
      if (request.getUserProperties().containsKey("revision")) {
         modelProperties.put("revision", request.getUserProperties().get("revision"));
      }

      if (request.getUserProperties().containsKey("changelist")) {
         modelProperties.put("changelist", request.getUserProperties().get("changelist"));
      }

      if (request.getUserProperties().containsKey("sha1")) {
         modelProperties.put("sha1", request.getUserProperties().get("sha1"));
      }
   }
}
