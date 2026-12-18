/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents;

import java.util.Locale;
import net.minecraft.network.chat.contents.TranslatableContents;

public class TranslatableFormatException
extends IllegalArgumentException {
    private static transient /* synthetic */ String WAyJXaKFPc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TranslatableFormatException(TranslatableContents contents, String error) {
        super(String.format(Locale.ROOT, "Error parsing: %s: %s", contents, error));
    }

    public TranslatableFormatException(TranslatableContents component, int invalidIndex) {
        super(String.format(Locale.ROOT, "Invalid index %d requested for %s", invalidIndex, component));
    }

    public TranslatableFormatException(TranslatableContents contents, Throwable cause) {
        super(String.format(Locale.ROOT, "Error while parsing: %s", contents), cause);
    }
}

