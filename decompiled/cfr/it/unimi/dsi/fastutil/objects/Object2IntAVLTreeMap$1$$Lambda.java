/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Comparator;

final class Object2IntAVLTreeMap$1$$Lambda
implements Comparator {
    private final Object2IntAVLTreeMap.1 arg$1;
    private static transient /* synthetic */ String NFNFBOUGmD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Object2IntAVLTreeMap$1$$Lambda(Object2IntAVLTreeMap.1 var1_1) {
        this.arg$1 = var1_1;
    }

    public int compare(Object object, Object object2) {
        return this.arg$1.lambda$new$1((Object2IntMap.Entry)object, (Object2IntMap.Entry)object2);
    }
}

