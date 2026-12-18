/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.localization.options;

import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import java.util.List;
import net.kyori.adventure.text.Component;

public class SplitFormatOptions
implements LocaleFormatOptions<List<Component>> {
    private final int splitLength;
    private boolean centered = false;
    private static transient /* synthetic */ String PYqnDbljDH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SplitFormatOptions() {
        this(40);
    }

    public SplitFormatOptions(int length) {
        this.splitLength = length;
    }

    public SplitFormatOptions centered() {
        this.centered = true;
        return this;
    }

    public SplitFormatOptions centered(boolean centered) {
        this.centered = centered;
        return this;
    }

    public int getSplitLength() {
        return this.splitLength;
    }

    public boolean isCentered() {
        return this.centered;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SplitFormatOptions)) {
            return false;
        }
        SplitFormatOptions that = (SplitFormatOptions)o;
        return this.splitLength == that.splitLength && this.centered == that.centered;
    }

    public int hashCode() {
        return (this.centered ? 1 : -1) * (4 + this.splitLength);
    }
}

