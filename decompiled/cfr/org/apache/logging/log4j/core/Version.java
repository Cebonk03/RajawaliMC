/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core;

public class Version {
    private static transient /* synthetic */ String WZphrBnxxv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void main(String[] args) {
        System.out.println(Version.getProductString());
    }

    public static String getProductString() {
        Package pkg = Version.class.getPackage();
        if (pkg == null) {
            return "Apache Log4j";
        }
        return String.format("%s %s", pkg.getSpecificationTitle(), pkg.getSpecificationVersion());
    }
}

