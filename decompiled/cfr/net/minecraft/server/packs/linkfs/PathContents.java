/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.linkfs;

import java.nio.file.Path;
import java.util.Map;
import net.minecraft.server.packs.linkfs.LinkFSPath;

interface PathContents {
    public static final PathContents MISSING = new PathContents(){
        private static transient /* synthetic */ String mhNiTRfMqy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public String toString() {
            return "empty";
        }
    };
    public static final PathContents RELATIVE = new PathContents(){
        private static transient /* synthetic */ String sNmMCVcKsv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public String toString() {
            return "relative";
        }
    };

    public record FileContents(Path contents) implements PathContents
    {
        private static transient /* synthetic */ String ZmQCtaoTlc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record DirectoryContents(Map<String, LinkFSPath> children) implements PathContents
    {
        private static transient /* synthetic */ String vvHDrbztzI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

