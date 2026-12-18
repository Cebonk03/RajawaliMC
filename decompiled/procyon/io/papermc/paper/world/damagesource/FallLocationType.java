// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.damagesource;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.translation.Translatable;

@NullMarked
@ApiStatus.Experimental
public sealed interface FallLocationType extends Translatable permits FallLocationTypeImpl
{
    public static final FallLocationType GENERIC = new FallLocationTypeImpl("generic");
    public static final FallLocationType LADDER = new FallLocationTypeImpl("ladder");
    public static final FallLocationType VINES = new FallLocationTypeImpl("vines");
    public static final FallLocationType WEEPING_VINES = new FallLocationTypeImpl("weeping_vines");
    public static final FallLocationType TWISTING_VINES = new FallLocationTypeImpl("twisting_vines");
    public static final FallLocationType SCAFFOLDING = new FallLocationTypeImpl("scaffolding");
    public static final FallLocationType OTHER_CLIMBABLE = new FallLocationTypeImpl("other_climbable");
    public static final FallLocationType WATER = new FallLocationTypeImpl("water");
    
    String id();
    
    String translationKey();
}
