/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.data.DataSource;

final class NbtContents$$Lambda
implements Function4 {
    private static transient /* synthetic */ String lSDHigTkWj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtContents$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new NbtContents((String)object, (Boolean)object2, (Optional)object3, (DataSource)object4);
    }
}

