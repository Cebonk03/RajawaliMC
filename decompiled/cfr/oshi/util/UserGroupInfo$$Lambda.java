/*
 * Decompiled with CFR 0.152.
 */
package oshi.util;

import java.util.function.Supplier;
import oshi.util.UserGroupInfo;

final class UserGroupInfo$$Lambda
implements Supplier {
    private static transient /* synthetic */ String aMZZHihmWz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UserGroupInfo$$Lambda() {
    }

    public Object get() {
        return UserGroupInfo.getGroupMap();
    }
}

