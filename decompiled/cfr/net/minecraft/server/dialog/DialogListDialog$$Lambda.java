/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.DialogListDialog;

final class DialogListDialog$$Lambda
implements Function5 {
    private static transient /* synthetic */ String ZGWgRCSoih = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DialogListDialog$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DialogListDialog((CommonDialogData)object, (HolderSet)object2, (Optional)object3, (Integer)object4, (Integer)object5);
    }
}

