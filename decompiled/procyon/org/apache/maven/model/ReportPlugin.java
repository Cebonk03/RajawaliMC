// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.io.Serializable;

public class ReportPlugin extends ConfigurationContainer implements Serializable, Cloneable
{
    private String groupId;
    private String artifactId;
    private String version;
    private List<ReportSet> reportSets;
    private Map<String, ReportSet> reportSetMap;
    
    public ReportPlugin() {
        this.groupId = "org.apache.maven.plugins";
        this.reportSetMap = null;
    }
    
    public void addReportSet(final ReportSet reportSet) {
        this.getReportSets().add(reportSet);
    }
    
    @Override
    public ReportPlugin clone() {
        try {
            final ReportPlugin copy = (ReportPlugin)super.clone();
            if (this.reportSets != null) {
                copy.reportSets = new ArrayList<ReportSet>();
                for (final ReportSet item : this.reportSets) {
                    copy.reportSets.add(item.clone());
                }
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getArtifactId() {
        return this.artifactId;
    }
    
    public String getGroupId() {
        return this.groupId;
    }
    
    public List<ReportSet> getReportSets() {
        if (this.reportSets == null) {
            this.reportSets = new ArrayList<ReportSet>();
        }
        return this.reportSets;
    }
    
    public String getVersion() {
        return this.version;
    }
    
    public void removeReportSet(final ReportSet reportSet) {
        this.getReportSets().remove(reportSet);
    }
    
    public void setArtifactId(final String artifactId) {
        this.artifactId = artifactId;
    }
    
    public void setGroupId(final String groupId) {
        this.groupId = groupId;
    }
    
    public void setReportSets(final List<ReportSet> reportSets) {
        this.reportSets = reportSets;
    }
    
    public void setVersion(final String version) {
        this.version = version;
    }
    
    public void flushReportSetMap() {
        this.reportSetMap = null;
    }
    
    public Map<String, ReportSet> getReportSetsAsMap() {
        if (this.reportSetMap == null) {
            this.reportSetMap = new LinkedHashMap<String, ReportSet>();
            if (this.getReportSets() != null) {
                for (final ReportSet reportSet : this.getReportSets()) {
                    this.reportSetMap.put(reportSet.getId(), reportSet);
                }
            }
        }
        return this.reportSetMap;
    }
    
    public String getKey() {
        return constructKey(this.groupId, this.artifactId);
    }
    
    public static String constructKey(final String groupId, final String artifactId) {
        return groupId + ":" + artifactId;
    }
}
