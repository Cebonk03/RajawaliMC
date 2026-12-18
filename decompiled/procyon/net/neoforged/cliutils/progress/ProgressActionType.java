// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.cliutils.progress;

import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.Map;

public enum ProgressActionType
{
    STEP('s', ProgressManager::setStep), 
    PROGRESS('p', (progressManager, value) -> {
        if (value.endsWith("%")) {
            progressManager.setPercentageProgress(Double.parseDouble(value.substring(0, value.length() - 1)));
        }
        else {
            progressManager.setProgress(Integer.parseInt(value));
        }
        return;
    }), 
    MAX_PROGRESS('m', (progressManager, value) -> progressManager.setMaxProgress(Integer.parseInt(value))), 
    INDETERMINATE('i', (progressManager, value) -> progressManager.setIndeterminate(Boolean.parseBoolean(value)));
    
    public static final Map<Character, ProgressActionType> TYPES;
    public final char identifier;
    public final BiConsumer<ProgressManager, String> acceptor;
    
    private ProgressActionType(final char identifier, final BiConsumer<ProgressManager, String> acceptor) {
        this.identifier = identifier;
        this.acceptor = acceptor;
    }
    
    static {
        TYPES = Arrays.stream(values()).collect(Collectors.toMap(val -> Character.valueOf(val.identifier), (Function<? super ProgressActionType, ? extends ProgressActionType>)Function.identity()));
    }
}
