/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.localization.options;

import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import gg.hoplite.silvera.localization.options.SplitFormatOptions;
import net.kyori.adventure.text.Component;

public class CenteredFormatOptions
implements LocaleFormatOptions<Component> {
    private static transient /* synthetic */ String vKAHBerlBR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SplitFormatOptions split() {
        SplitFormatOptions slf = new SplitFormatOptions();
        return slf.centered();
    }

    public SplitFormatOptions split(int length) {
        SplitFormatOptions slf = new SplitFormatOptions(length);
        return slf.centered();
    }

    public boolean equals(Object o) {
        return o instanceof CenteredFormatOptions;
    }

    public int hashCode() {
        return 3;
    }
}

