/*
 * Decompiled with CFR 0.152.
 */
package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import net.md_5.bungee.api.chat.HoverEvent;

@Deprecated
public abstract class Content {
    @Deprecated
    public Content() {
    }

    @Deprecated
    public abstract HoverEvent.Action requiredAction();

    @Deprecated
    public void assertAction(HoverEvent.Action input) throws UnsupportedOperationException {
        if (input != this.requiredAction()) {
            throw new UnsupportedOperationException("Action " + (Object)((Object)input) + " not compatible! Expected " + (Object)((Object)this.requiredAction()));
        }
    }

    @Deprecated
    @Generated
    public String toString() {
        return "Content()";
    }

    @Deprecated
    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Content)) {
            return false;
        }
        Content other = (Content)o;
        return other.canEqual(this);
    }

    @Deprecated
    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof Content;
    }

    @Deprecated
    @Generated
    public int hashCode() {
        boolean result = true;
        return 1;
    }
}

