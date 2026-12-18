// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.plugin;

import java.util.Iterator;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.ReportSet;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultReportConfigurationExpander implements ReportConfigurationExpander
{
    @Override
    public void expandPluginConfiguration(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Reporting reporting = model.getReporting();
        if (reporting != null) {
            for (final ReportPlugin reportPlugin : reporting.getPlugins()) {
                final Xpp3Dom parentDom = (Xpp3Dom)reportPlugin.getConfiguration();
                if (parentDom != null) {
                    for (final ReportSet execution : reportPlugin.getReportSets()) {
                        Xpp3Dom childDom = (Xpp3Dom)execution.getConfiguration();
                        childDom = Xpp3Dom.mergeXpp3Dom(childDom, new Xpp3Dom(parentDom));
                        execution.setConfiguration(childDom);
                    }
                }
            }
        }
    }
}
