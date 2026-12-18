// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.plugin;

import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.ReportSet;
import java.util.Iterator;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.Build;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import org.apache.maven.model.InputSource;
import org.apache.maven.model.InputLocation;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultReportingConverter implements ReportingConverter
{
    private final InputLocation location;
    
    public DefaultReportingConverter() {
        final String modelId = "org.apache.maven:maven-model-builder:" + this.getClass().getPackage().getImplementationVersion() + ":reporting-converter";
        final InputSource inputSource = new InputSource();
        inputSource.setModelId(modelId);
        (this.location = new InputLocation(-1, -1, inputSource)).setLocation(0, this.location);
    }
    
    @Override
    public void convertReporting(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Reporting reporting = model.getReporting();
        if (reporting == null) {
            return;
        }
        Build build = model.getBuild();
        if (build == null) {
            build = new Build();
            model.setBuild(build);
            model.setLocation("build", this.location);
        }
        Plugin sitePlugin = this.findSitePlugin(build);
        if (sitePlugin == null) {
            sitePlugin = new Plugin();
            sitePlugin.setArtifactId("maven-site-plugin");
            sitePlugin.setLocation("artifactId", this.location);
            PluginManagement pluginManagement = build.getPluginManagement();
            if (pluginManagement == null) {
                pluginManagement = new PluginManagement();
                build.setPluginManagement(pluginManagement);
            }
            pluginManagement.addPlugin(sitePlugin);
        }
        Xpp3Dom configuration = (Xpp3Dom)sitePlugin.getConfiguration();
        if (configuration == null) {
            configuration = new Xpp3Dom("configuration", (Object)this.location);
            sitePlugin.setConfiguration(configuration);
        }
        Xpp3Dom reportPlugins = configuration.getChild("reportPlugins");
        if (reportPlugins != null) {
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.WARNING, ModelProblem.Version.BASE).setMessage("Reporting configuration should be done in <reporting> section, not in maven-site-plugin <configuration> as reportPlugins parameter.").setLocation(sitePlugin.getLocation("configuration")));
            return;
        }
        if (configuration.getChild("outputDirectory") == null) {
            this.addDom(configuration, "outputDirectory", reporting.getOutputDirectory(), reporting.getLocation((Object)"outputDirectory"));
        }
        reportPlugins = new Xpp3Dom("reportPlugins", (Object)this.location);
        configuration.addChild(reportPlugins);
        boolean hasMavenProjectInfoReportsPlugin = false;
        for (final ReportPlugin plugin : reporting.getPlugins()) {
            final Xpp3Dom reportPlugin = this.convert(plugin);
            reportPlugins.addChild(reportPlugin);
            if (!reporting.isExcludeDefaults() && !hasMavenProjectInfoReportsPlugin && "org.apache.maven.plugins".equals(plugin.getGroupId()) && "maven-project-info-reports-plugin".equals(plugin.getArtifactId())) {
                hasMavenProjectInfoReportsPlugin = true;
            }
        }
        if (!reporting.isExcludeDefaults() && !hasMavenProjectInfoReportsPlugin) {
            final Xpp3Dom dom = new Xpp3Dom("reportPlugin", (Object)this.location);
            this.addDom(dom, "groupId", "org.apache.maven.plugins");
            this.addDom(dom, "artifactId", "maven-project-info-reports-plugin");
            reportPlugins.addChild(dom);
        }
    }
    
    private Plugin findSitePlugin(final Build build) {
        for (final Plugin plugin : build.getPlugins()) {
            if (this.isSitePlugin(plugin)) {
                return plugin;
            }
        }
        final PluginManagement pluginManagement = build.getPluginManagement();
        if (pluginManagement != null) {
            for (final Plugin plugin2 : pluginManagement.getPlugins()) {
                if (this.isSitePlugin(plugin2)) {
                    return plugin2;
                }
            }
        }
        return null;
    }
    
    private boolean isSitePlugin(final Plugin plugin) {
        return "maven-site-plugin".equals(plugin.getArtifactId()) && "org.apache.maven.plugins".equals(plugin.getGroupId());
    }
    
    private Xpp3Dom convert(final ReportPlugin plugin) {
        final Xpp3Dom dom = new Xpp3Dom("reportPlugin", (Object)plugin.getLocation(""));
        this.addDom(dom, "groupId", plugin.getGroupId(), plugin.getLocation("groupId"));
        this.addDom(dom, "artifactId", plugin.getArtifactId(), plugin.getLocation("artifactId"));
        this.addDom(dom, "version", plugin.getVersion(), plugin.getLocation("version"));
        Xpp3Dom configuration = (Xpp3Dom)plugin.getConfiguration();
        if (configuration != null) {
            configuration = new Xpp3Dom(configuration);
            dom.addChild(configuration);
        }
        if (!plugin.getReportSets().isEmpty()) {
            final Xpp3Dom reportSets = new Xpp3Dom("reportSets", (Object)plugin.getLocation("reportSets"));
            for (final ReportSet reportSet : plugin.getReportSets()) {
                final Xpp3Dom rs = this.convert(reportSet);
                reportSets.addChild(rs);
            }
            dom.addChild(reportSets);
        }
        return dom;
    }
    
    private Xpp3Dom convert(final ReportSet reportSet) {
        final Xpp3Dom dom = new Xpp3Dom("reportSet", (Object)reportSet.getLocation(""));
        final InputLocation idLocation = reportSet.getLocation("id");
        this.addDom(dom, "id", reportSet.getId(), (idLocation == null) ? this.location : idLocation);
        Xpp3Dom configuration = (Xpp3Dom)reportSet.getConfiguration();
        if (configuration != null) {
            configuration = new Xpp3Dom(configuration);
            dom.addChild(configuration);
        }
        if (!reportSet.getReports().isEmpty()) {
            final InputLocation location = reportSet.getLocation("reports");
            final Xpp3Dom reports = new Xpp3Dom("reports", (Object)location);
            int n = 0;
            for (final String report : reportSet.getReports()) {
                this.addDom(reports, "report", report, (location == null) ? null : location.getLocation(n++));
            }
            dom.addChild(reports);
        }
        return dom;
    }
    
    private void addDom(final Xpp3Dom parent, final String childName, final String childValue) {
        this.addDom(parent, childName, childValue, this.location);
    }
    
    private void addDom(final Xpp3Dom parent, final String childName, final String childValue, final InputLocation location) {
        if (StringUtils.isNotEmpty(childValue)) {
            parent.addChild(this.newDom(childName, childValue, location));
        }
    }
    
    private Xpp3Dom newDom(final String name, final String value, final InputLocation location) {
        final Xpp3Dom dom = new Xpp3Dom(name, (Object)location);
        dom.setValue(value);
        return dom;
    }
}
