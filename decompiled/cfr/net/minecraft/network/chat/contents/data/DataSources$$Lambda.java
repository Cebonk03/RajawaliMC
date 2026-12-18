/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.contents.data;

import java.util.function.Function;
import net.minecraft.network.chat.contents.data.DataSource;

final class DataSources$$Lambda
implements Function {
    private static transient /* synthetic */ String EoJLXUcawe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataSources$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DataSource)object).codec();
    }
}

