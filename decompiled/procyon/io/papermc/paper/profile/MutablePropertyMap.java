// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.profile;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.Multimap;
import org.jspecify.annotations.NullMarked;
import com.mojang.authlib.properties.PropertyMap;

@NullMarked
public class MutablePropertyMap extends PropertyMap
{
    private final Multimap<String, Property> properties;
    
    public MutablePropertyMap() {
        super((Multimap<String, Property>)ImmutableMultimap.of());
        this.properties = (Multimap<String, Property>)HashMultimap.create();
    }
    
    public MutablePropertyMap(final Multimap<String, Property> properties) {
        this();
        this.putAll(properties);
    }
    
    @Override
    protected Multimap<String, Property> delegate() {
        return this.properties;
    }
}
