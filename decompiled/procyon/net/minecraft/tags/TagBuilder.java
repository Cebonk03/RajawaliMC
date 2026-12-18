// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.resources.Identifier;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

public class TagBuilder
{
    private final List<TagEntry> entries;
    
    public TagBuilder() {
        this.entries = new ArrayList<TagEntry>();
    }
    
    public static TagBuilder create() {
        return new TagBuilder();
    }
    
    public List<TagEntry> build() {
        return List.copyOf((Collection<? extends TagEntry>)this.entries);
    }
    
    public TagBuilder add(final TagEntry entry) {
        this.entries.add(entry);
        return this;
    }
    
    public TagBuilder addElement(final Identifier elementLocation) {
        return this.add(TagEntry.element(elementLocation));
    }
    
    public TagBuilder addOptionalElement(final Identifier elementLocation) {
        return this.add(TagEntry.optionalElement(elementLocation));
    }
    
    public TagBuilder addTag(final Identifier tagLocation) {
        return this.add(TagEntry.tag(tagLocation));
    }
    
    public TagBuilder addOptionalTag(final Identifier tagLocation) {
        return this.add(TagEntry.optionalTag(tagLocation));
    }
}
