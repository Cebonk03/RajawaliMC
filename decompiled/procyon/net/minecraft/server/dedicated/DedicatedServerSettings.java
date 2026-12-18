// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import java.util.function.UnaryOperator;
import java.io.File;
import joptsimple.OptionSet;
import java.nio.file.Path;

public class DedicatedServerSettings
{
    private final Path source;
    private DedicatedServerProperties properties;
    
    public DedicatedServerSettings(final OptionSet optionset) {
        this.source = ((File)optionset.valueOf("config")).toPath();
        this.properties = DedicatedServerProperties.fromFile(this.source, optionset);
    }
    
    public DedicatedServerProperties getProperties() {
        return this.properties;
    }
    
    public void forceSave() {
        this.properties.store(this.source);
    }
    
    public DedicatedServerSettings update(final UnaryOperator<DedicatedServerProperties> propertiesOperator) {
        (this.properties = propertiesOperator.apply(this.properties)).store(this.source);
        return this;
    }
}
