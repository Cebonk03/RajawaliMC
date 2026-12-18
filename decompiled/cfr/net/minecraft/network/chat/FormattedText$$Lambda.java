/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.Optional;
import net.minecraft.network.chat.FormattedText;

final class FormattedText$$Lambda
implements FormattedText.ContentConsumer {
    private final StringBuilder arg$1;
    private static transient /* synthetic */ String HZUQUuQQfz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FormattedText$$Lambda(StringBuilder stringBuilder) {
        this.arg$1 = stringBuilder;
    }

    public Optional accept(String string) {
        return FormattedText.lambda$getString$0(this.arg$1, string);
    }
}

