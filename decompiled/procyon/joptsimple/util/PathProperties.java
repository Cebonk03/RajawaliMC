// 
// Decompiled by Procyon v0.6.0
// 

package joptsimple.util;

import java.nio.file.Path;

public enum PathProperties
{
    FILE_EXISTING("FILE_EXISTING", 0, "file.existing"), 
    DIRECTORY_EXISTING("DIRECTORY_EXISTING", 1, "directory.existing"), 
    NOT_EXISTING("NOT_EXISTING", 2, "file.not.existing"), 
    FILE_OVERWRITABLE("FILE_OVERWRITABLE", 3, "file.overwritable"), 
    READABLE("READABLE", 4, "file.readable"), 
    WRITABLE("WRITABLE", 5, "file.writable");
    
    private final String messageKey;
    
    private PathProperties(final String messageKey) {
        this.messageKey = messageKey;
    }
    
    abstract boolean accept(final Path p0);
    
    String getMessageKey() {
        return this.messageKey;
    }
}
