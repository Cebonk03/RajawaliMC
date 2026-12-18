// 
// Decompiled by Procyon v0.6.0
// 

package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import net.md_5.bungee.api.chat.HoverEvent;

@Deprecated
public abstract class Content
{
    @Deprecated
    public Content() {
    }
    
    @Deprecated
    public abstract HoverEvent.Action requiredAction();
    
    @Deprecated
    public void assertAction(final HoverEvent.Action input) throws UnsupportedOperationException {
        if (input != this.requiredAction()) {
            throw new UnsupportedOperationException("Action " + input + " not compatible! Expected " + this.requiredAction());
        }
    }
    
    @Deprecated
    @Generated
    @Override
    public String toString() {
        return "Content()";
    }
    
    @Deprecated
    @Generated
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Content)) {
            return false;
        }
        final Content other = (Content)o;
        return other.canEqual(this);
    }
    
    @Deprecated
    @Generated
    protected boolean canEqual(final Object other) {
        return other instanceof Content;
    }
    
    @Deprecated
    @Generated
    @Override
    public int hashCode() {
        final int result = 1;
        return 1;
    }
}
