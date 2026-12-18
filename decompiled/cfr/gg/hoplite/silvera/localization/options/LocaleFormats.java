/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.localization.options;

import gg.hoplite.silvera.localization.options.CenteredFormatOptions;
import gg.hoplite.silvera.localization.options.JsonFormatOptions;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import gg.hoplite.silvera.localization.options.NormalFormatOptions;
import gg.hoplite.silvera.localization.options.PlainTextFormatOptions;
import gg.hoplite.silvera.localization.options.SplitFormatOptions;

public final class LocaleFormats {
    private static final PlainTextFormatOptions PLAIN_TEXT = new PlainTextFormatOptions();
    private static final JsonFormatOptions JSON = new JsonFormatOptions();
    private static final CenteredFormatOptions CENTERED = new CenteredFormatOptions();
    private static final NormalFormatOptions NORMAL = new NormalFormatOptions();
    private static transient /* synthetic */ String BFPDRoXlnb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static LocaleFormatOptions<String> plainText() {
        return PLAIN_TEXT;
    }

    public static JsonFormatOptions json() {
        return JSON;
    }

    public static CenteredFormatOptions centered() {
        return CENTERED;
    }

    public static SplitFormatOptions split() {
        return new SplitFormatOptions();
    }

    public static SplitFormatOptions split(int length) {
        return new SplitFormatOptions(length);
    }

    public static NormalFormatOptions normal() {
        return NORMAL;
    }

    private LocaleFormats() {
    }
}

