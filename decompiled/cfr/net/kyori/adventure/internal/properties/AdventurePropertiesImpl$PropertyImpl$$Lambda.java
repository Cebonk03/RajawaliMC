/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.internal.properties;

import java.util.function.Function;
import net.kyori.adventure.internal.properties.AdventureProperties;
import net.kyori.adventure.internal.properties.AdventurePropertiesImpl;

final class AdventurePropertiesImpl$PropertyImpl$$Lambda
implements Function {
    private final AdventurePropertiesImpl.PropertyImpl arg$1;
    private static transient /* synthetic */ String fgpkTteTJc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AdventurePropertiesImpl$PropertyImpl$$Lambda(AdventurePropertiesImpl.PropertyImpl propertyImpl) {
        this.arg$1 = propertyImpl;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$value$0((AdventureProperties.DefaultOverrideProvider)object);
    }
}

