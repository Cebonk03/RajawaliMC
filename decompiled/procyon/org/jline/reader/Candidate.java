// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

import java.util.Objects;

public class Candidate implements Comparable<Candidate>
{
    private final String value;
    private final String displ;
    private final String group;
    private final String descr;
    private final String suffix;
    private final String key;
    private final boolean complete;
    
    public Candidate(final String value) {
        this(value, value, null, null, null, null, true);
    }
    
    public Candidate(final String value, final String displ, final String group, final String descr, final String suffix, final String key, final boolean complete) {
        this.value = Objects.requireNonNull(value);
        this.displ = Objects.requireNonNull(displ);
        this.group = group;
        this.descr = descr;
        this.suffix = suffix;
        this.key = key;
        this.complete = complete;
    }
    
    public String value() {
        return this.value;
    }
    
    public String displ() {
        return this.displ;
    }
    
    public String group() {
        return this.group;
    }
    
    public String descr() {
        return this.descr;
    }
    
    public String suffix() {
        return this.suffix;
    }
    
    public String key() {
        return this.key;
    }
    
    public boolean complete() {
        return this.complete;
    }
    
    @Override
    public int compareTo(final Candidate o) {
        return this.value.compareTo(o.value);
    }
    
    @Override
    public String toString() {
        return "Candidate{" + this.value + "}";
    }
}
