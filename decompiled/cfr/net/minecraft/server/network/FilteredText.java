/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import java.util.Objects;
import net.minecraft.network.chat.FilterMask;
import org.jspecify.annotations.Nullable;

public record FilteredText(String raw, FilterMask mask) {
    public static final FilteredText EMPTY = FilteredText.passThrough("");
    private static transient /* synthetic */ String LSKrpWJeio = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static FilteredText passThrough(String raw) {
        return new FilteredText(raw, FilterMask.PASS_THROUGH);
    }

    public static FilteredText fullyFiltered(String raw) {
        return new FilteredText(raw, FilterMask.FULLY_FILTERED);
    }

    public @Nullable String filtered() {
        return this.mask.apply(this.raw);
    }

    public String filteredOrEmpty() {
        return Objects.requireNonNullElse(this.filtered(), "");
    }

    public boolean isFiltered() {
        return !this.mask.isEmpty();
    }
}

