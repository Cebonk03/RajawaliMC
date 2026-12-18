/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog.body;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.server.dialog.body.ItemBody;
import net.minecraft.world.item.ItemStack;

final class ItemBody$$Lambda
implements Function6 {
    private static transient /* synthetic */ String TqsKLuqvzd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemBody$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new ItemBody((ItemStack)object, (Optional)object2, (Boolean)object3, (Boolean)object4, (Integer)object5, (Integer)object6);
    }
}

