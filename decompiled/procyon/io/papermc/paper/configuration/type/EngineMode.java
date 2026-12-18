// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type;

import io.papermc.paper.configuration.serializer.EngineModeSerializer;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public enum EngineMode
{
    HIDE(1, "hide ores"), 
    OBFUSCATE(2, "obfuscate"), 
    OBFUSCATE_LAYER(3, "obfuscate layer");
    
    public static final ScalarSerializer<EngineMode> SERIALIZER;
    private final int id;
    private final String description;
    
    private EngineMode(final int id, final String description) {
        this.id = id;
        this.description = description;
    }
    
    public static EngineMode valueOf(final int id) {
        for (final EngineMode engineMode : values()) {
            if (engineMode.getId() == id) {
                return engineMode;
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + id);
    }
    
    public int getId() {
        return this.id;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    static {
        SERIALIZER = new EngineModeSerializer();
    }
}
