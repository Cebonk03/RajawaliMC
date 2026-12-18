// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public class Reference implements Binding
{
    private final String name;
    
    public Reference(final String name) {
        this.name = name;
    }
    
    public String name() {
        return this.name;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Reference func = (Reference)o;
        return this.name.equals(func.name);
    }
    
    @Override
    public int hashCode() {
        return this.name.hashCode();
    }
    
    @Override
    public String toString() {
        return "Reference[" + this.name + ']';
    }
}
