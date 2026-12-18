// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.function.UnaryOperator;

public interface PackSource
{
    public static final UnaryOperator<Component> NO_DECORATION = UnaryOperator.identity();
    public static final PackSource DEFAULT = create(PackSource.NO_DECORATION, true);
    public static final PackSource BUILT_IN = create(decorateWithSource("pack.source.builtin"), true);
    public static final PackSource FEATURE = create(decorateWithSource("pack.source.feature"), false);
    public static final PackSource WORLD = create(decorateWithSource("pack.source.world"), true);
    public static final PackSource SERVER = create(decorateWithSource("pack.source.server"), true);
    
    Component decorate(final Component p0);
    
    boolean shouldAddAutomatically();
    
    default PackSource create(final UnaryOperator<Component> decorator, final boolean shouldAddAutomatically) {
        return new PackSource() {
            @Override
            public Component decorate(final Component name) {
                return (Component)decorator.apply(name);
            }
            
            @Override
            public boolean shouldAddAutomatically() {
                return shouldAddAutomatically;
            }
        };
    }
    
    default UnaryOperator<Component> decorateWithSource(final String translationKey) {
        final Component component = Component.translatable(translationKey);
        return (UnaryOperator<Component>)(name -> Component.translatable("pack.nameAndSource", name, component).withStyle(ChatFormatting.GRAY));
    }
}
