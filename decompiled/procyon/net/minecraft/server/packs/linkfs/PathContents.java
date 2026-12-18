// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.linkfs;

import java.nio.file.Path;
import java.util.Map;

interface PathContents
{
    public static final PathContents MISSING = new PathContents() {
        @Override
        public String toString() {
            return "empty";
        }
    };
    public static final PathContents RELATIVE = new PathContents() {
        @Override
        public String toString() {
            return "relative";
        }
    };
    
    record DirectoryContents(Map<String, LinkFSPath> children) implements PathContents {}
    
    record FileContents(Path contents) implements PathContents {}
}
