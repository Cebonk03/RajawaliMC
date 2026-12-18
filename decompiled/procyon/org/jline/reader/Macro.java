// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

public class Macro implements Binding
{
    private final String sequence;
    
    public Macro(final String sequence) {
        this.sequence = sequence;
    }
    
    public String getSequence() {
        return this.sequence;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Macro macro = (Macro)o;
        return this.sequence.equals(macro.sequence);
    }
    
    @Override
    public int hashCode() {
        return this.sequence.hashCode();
    }
    
    @Override
    public String toString() {
        return "Macro[" + this.sequence + ']';
    }
}
