/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeLayer;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.WeatherAttributes;

final class WeatherAttributes$$Lambda
implements EnvironmentAttributeLayer.TimeBased {
    private final WeatherAttributes.WeatherAccess arg$1;
    private final EnvironmentAttributeMap.Entry arg$2;
    private final EnvironmentAttribute arg$3;
    private final EnvironmentAttributeMap.Entry arg$4;
    private static transient /* synthetic */ String MASxFKyXTt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatherAttributes$$Lambda(WeatherAttributes.WeatherAccess weatherAccess, EnvironmentAttributeMap.Entry entry, EnvironmentAttribute environmentAttribute, EnvironmentAttributeMap.Entry entry2) {
        this.arg$1 = weatherAccess;
        this.arg$2 = entry;
        this.arg$3 = environmentAttribute;
        this.arg$4 = entry2;
    }

    public Object applyTimeBased(Object object, int n) {
        return WeatherAttributes.lambda$addLayer$0(this.arg$1, this.arg$2, this.arg$3, this.arg$4, object, n);
    }
}

