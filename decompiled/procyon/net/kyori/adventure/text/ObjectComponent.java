// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.object.ObjectContents;

public interface ObjectComponent extends BuildableComponent<ObjectComponent, Builder>, ScopedComponent<ObjectComponent>
{
    @NotNull
    ObjectContents contents();
    
    @NotNull
    ObjectComponent contents(@NotNull final ObjectContents contents);
    
    @NotNull
    default Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.concat((Stream<? extends ExaminableProperty>)Stream.of(ExaminableProperty.of("contents", (Object)this.contents())), super.examinableProperties());
    }
    
    public interface Builder extends ComponentBuilder<ObjectComponent, Builder>
    {
        @NotNull
        Builder contents(@NotNull final ObjectContents objectContents);
    }
}
