/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.internal;

public class LogManagerStatus {
    private static boolean initialized = false;
    private static transient /* synthetic */ String thKOPqEDnJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void setInitialized(boolean managerStatus) {
        initialized = managerStatus;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}

