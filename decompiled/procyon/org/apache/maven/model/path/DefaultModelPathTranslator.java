// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import org.apache.maven.model.Reporting;
import java.util.List;
import java.util.Iterator;
import org.apache.maven.model.Build;
import java.util.ArrayList;
import org.apache.maven.model.Resource;
import org.apache.maven.model.building.ModelBuildingRequest;
import java.io.File;
import org.apache.maven.model.Model;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelPathTranslator implements ModelPathTranslator
{
    @Inject
    private PathTranslator pathTranslator;
    
    public DefaultModelPathTranslator setPathTranslator(final PathTranslator pathTranslator) {
        this.pathTranslator = pathTranslator;
        return this;
    }
    
    @Override
    public void alignToBaseDirectory(final Model model, final File basedir, final ModelBuildingRequest request) {
        if (model == null || basedir == null) {
            return;
        }
        final Build build = model.getBuild();
        if (build != null) {
            build.setDirectory(this.alignToBaseDirectory(build.getDirectory(), basedir));
            build.setSourceDirectory(this.alignToBaseDirectory(build.getSourceDirectory(), basedir));
            build.setTestSourceDirectory(this.alignToBaseDirectory(build.getTestSourceDirectory(), basedir));
            build.setScriptSourceDirectory(this.alignToBaseDirectory(build.getScriptSourceDirectory(), basedir));
            for (final Resource resource : build.getResources()) {
                resource.setDirectory(this.alignToBaseDirectory(resource.getDirectory(), basedir));
            }
            for (final Resource resource : build.getTestResources()) {
                resource.setDirectory(this.alignToBaseDirectory(resource.getDirectory(), basedir));
            }
            if (build.getFilters() != null) {
                final List<String> filters = new ArrayList<String>(build.getFilters().size());
                for (final String filter : build.getFilters()) {
                    filters.add(this.alignToBaseDirectory(filter, basedir));
                }
                build.setFilters(filters);
            }
            build.setOutputDirectory(this.alignToBaseDirectory(build.getOutputDirectory(), basedir));
            build.setTestOutputDirectory(this.alignToBaseDirectory(build.getTestOutputDirectory(), basedir));
        }
        final Reporting reporting = model.getReporting();
        if (reporting != null) {
            reporting.setOutputDirectory(this.alignToBaseDirectory(reporting.getOutputDirectory(), basedir));
        }
    }
    
    private String alignToBaseDirectory(final String path, final File basedir) {
        return this.pathTranslator.alignToBaseDirectory(path, basedir);
    }
}
