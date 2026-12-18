// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class PluginExecution extends ConfigurationContainer implements Serializable, Cloneable
{
    private String id;
    private String phase;
    private int priority;
    private List<String> goals;
    public static final String DEFAULT_EXECUTION_ID = "default";
    
    public PluginExecution() {
        this.id = "default";
        this.priority = 0;
    }
    
    public void addGoal(final String string) {
        this.getGoals().add(string);
    }
    
    @Override
    public PluginExecution clone() {
        try {
            final PluginExecution copy = (PluginExecution)super.clone();
            if (this.goals != null) {
                (copy.goals = new ArrayList<String>()).addAll(this.goals);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public List<String> getGoals() {
        if (this.goals == null) {
            this.goals = new ArrayList<String>();
        }
        return this.goals;
    }
    
    public String getId() {
        return this.id;
    }
    
    public String getPhase() {
        return this.phase;
    }
    
    public int getPriority() {
        return this.priority;
    }
    
    public void removeGoal(final String string) {
        this.getGoals().remove(string);
    }
    
    public void setGoals(final List<String> goals) {
        this.goals = goals;
    }
    
    public void setId(final String id) {
        this.id = id;
    }
    
    public void setPhase(final String phase) {
        this.phase = phase;
    }
    
    public void setPriority(final int priority) {
        this.priority = priority;
    }
    
    @Override
    public String toString() {
        return this.getId();
    }
}
