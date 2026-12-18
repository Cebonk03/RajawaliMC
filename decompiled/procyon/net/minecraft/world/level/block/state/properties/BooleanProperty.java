// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import java.util.Optional;
import java.util.List;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess;

public final class BooleanProperty extends Property<Boolean> implements PropertyAccess<Boolean>
{
    private static final List<Boolean> VALUES;
    private static final int TRUE_INDEX = 0;
    private static final int FALSE_INDEX = 1;
    private static final Boolean[] BY_ID;
    
    @Override
    public final int moonrise$getIdFor(final Boolean value) {
        return ((boolean)value) ? 1 : 0;
    }
    
    private BooleanProperty(final String name) {
        super(name, Boolean.class);
        this.moonrise$setById(BooleanProperty.BY_ID);
    }
    
    @Override
    public List<Boolean> getPossibleValues() {
        return BooleanProperty.VALUES;
    }
    
    public static BooleanProperty create(final String name) {
        return new BooleanProperty(name);
    }
    
    @Override
    public Optional<Boolean> getValue(final String value) {
        return switch (value) {
            case "true" -> Optional.of(true);
            case "false" -> Optional.of(false);
            default -> Optional.empty();
        };
    }
    
    @Override
    public String getName(final Boolean value) {
        return value.toString();
    }
    
    @Override
    public int getInternalIndex(final Boolean value) {
        return (int)(Object)!value;
    }
    
    static {
        VALUES = List.of(true, false);
        BY_ID = new Boolean[] { Boolean.FALSE, Boolean.TRUE };
    }
}
