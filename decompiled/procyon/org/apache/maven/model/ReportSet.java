// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class ReportSet extends ConfigurationContainer implements Serializable, Cloneable
{
    private String id;
    private List<String> reports;
    
    public ReportSet() {
        this.id = "default";
    }
    
    public void addReport(final String string) {
        this.getReports().add(string);
    }
    
    @Override
    public ReportSet clone() {
        try {
            final ReportSet copy = (ReportSet)super.clone();
            if (this.reports != null) {
                (copy.reports = new ArrayList<String>()).addAll(this.reports);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getId() {
        return this.id;
    }
    
    public List<String> getReports() {
        if (this.reports == null) {
            this.reports = new ArrayList<String>();
        }
        return this.reports;
    }
    
    public void removeReport(final String string) {
        this.getReports().remove(string);
    }
    
    public void setId(final String id) {
        this.id = id;
    }
    
    public void setReports(final List<String> reports) {
        this.reports = reports;
    }
    
    @Override
    public String toString() {
        return this.getId();
    }
}
