/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function3;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.ConfirmationDialog;

final class ConfirmationDialog$$Lambda
implements Function3 {
    private static transient /* synthetic */ String oknrusGFJl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConfirmationDialog$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ConfirmationDialog((CommonDialogData)object, (ActionButton)object2, (ActionButton)object3);
    }
}

