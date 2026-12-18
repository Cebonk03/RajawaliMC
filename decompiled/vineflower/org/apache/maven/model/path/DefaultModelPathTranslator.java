package org.apache.maven.model.path;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.Build;
import org.apache.maven.model.Model;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.Resource;
import org.apache.maven.model.building.ModelBuildingRequest;

@Named
@Singleton
public class DefaultModelPathTranslator implements ModelPathTranslator {
   @Inject
   private PathTranslator pathTranslator;

   public DefaultModelPathTranslator setPathTranslator(PathTranslator pathTranslator) {
      this.pathTranslator = pathTranslator;
      return this;
   }

   @Override
   public void alignToBaseDirectory(Model model, File basedir, ModelBuildingRequest request) {
      if (model != null && basedir != null) {
         Build build = model.getBuild();
         if (build != null) {
            build.setDirectory(this.alignToBaseDirectory(build.getDirectory(), basedir));
            build.setSourceDirectory(this.alignToBaseDirectory(build.getSourceDirectory(), basedir));
            build.setTestSourceDirectory(this.alignToBaseDirectory(build.getTestSourceDirectory(), basedir));
            build.setScriptSourceDirectory(this.alignToBaseDirectory(build.getScriptSourceDirectory(), basedir));

            for (Resource resource : build.getResources()) {
               resource.setDirectory(this.alignToBaseDirectory(resource.getDirectory(), basedir));
            }

            for (Resource resource : build.getTestResources()) {
               resource.setDirectory(this.alignToBaseDirectory(resource.getDirectory(), basedir));
            }

            if (build.getFilters() != null) {
               List<String> filters = new ArrayList<>(build.getFilters().size());

               for (String filter : build.getFilters()) {
                  filters.add(this.alignToBaseDirectory(filter, basedir));
               }

               build.setFilters(filters);
            }

            build.setOutputDirectory(this.alignToBaseDirectory(build.getOutputDirectory(), basedir));
            build.setTestOutputDirectory(this.alignToBaseDirectory(build.getTestOutputDirectory(), basedir));
         }

         Reporting reporting = model.getReporting();
         if (reporting != null) {
            reporting.setOutputDirectory(this.alignToBaseDirectory(reporting.getOutputDirectory(), basedir));
         }
      }
   }

   private String alignToBaseDirectory(String path, File basedir) {
      return this.pathTranslator.alignToBaseDirectory(path, basedir);
   }
}
