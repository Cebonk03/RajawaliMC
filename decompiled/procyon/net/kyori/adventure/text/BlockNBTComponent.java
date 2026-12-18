// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface BlockNBTComponent extends NBTComponent<BlockNBTComponent, Builder>, ScopedComponent<BlockNBTComponent>
{
    @NotNull
    BlockNBTComponent.Pos pos();
    
    @Contract(pure = true)
    @NotNull
    BlockNBTComponent pos(@NotNull final BlockNBTComponent.Pos pos);
    
    @Contract(pure = true)
    @NotNull
    default BlockNBTComponent localPos(final double left, final double up, final double forwards) {
        return this.pos((BlockNBTComponent.Pos)BlockNBTComponent.LocalPos.localPos(left, up, forwards));
    }
    
    @Contract(pure = true)
    @NotNull
    default BlockNBTComponent worldPos(final BlockNBTComponent.WorldPos.Coordinate x, final BlockNBTComponent.WorldPos.Coordinate y, final BlockNBTComponent.WorldPos.Coordinate z) {
        return this.pos((BlockNBTComponent.Pos)BlockNBTComponent.WorldPos.worldPos(x, y, z));
    }
    
    @Contract(pure = true)
    @NotNull
    default BlockNBTComponent absoluteWorldPos(final int x, final int y, final int z) {
        return this.worldPos(BlockNBTComponent.WorldPos.Coordinate.absolute(x), BlockNBTComponent.WorldPos.Coordinate.absolute(y), BlockNBTComponent.WorldPos.Coordinate.absolute(z));
    }
    
    @Contract(pure = true)
    @NotNull
    default BlockNBTComponent relativeWorldPos(final int x, final int y, final int z) {
        return this.worldPos(BlockNBTComponent.WorldPos.Coordinate.relative(x), BlockNBTComponent.WorldPos.Coordinate.relative(y), BlockNBTComponent.WorldPos.Coordinate.relative(z));
    }
    
    @NotNull
    default Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.concat((Stream<? extends ExaminableProperty>)Stream.of(ExaminableProperty.of("pos", (Object)this.pos())), super.examinableProperties());
    }
    
    public interface Builder extends NBTComponentBuilder<BlockNBTComponent, Builder>
    {
        @Contract("_ -> this")
        @NotNull
        Builder pos(@NotNull final BlockNBTComponent.Pos pos);
        
        @Contract("_, _, _ -> this")
        @NotNull
        default Builder localPos(final double left, final double up, final double forwards) {
            return this.pos((BlockNBTComponent.Pos)BlockNBTComponent.LocalPos.localPos(left, up, forwards));
        }
        
        @Contract("_, _, _ -> this")
        @NotNull
        default Builder worldPos(final BlockNBTComponent.WorldPos.Coordinate x, final BlockNBTComponent.WorldPos.Coordinate y, final BlockNBTComponent.WorldPos.Coordinate z) {
            return this.pos((BlockNBTComponent.Pos)BlockNBTComponent.WorldPos.worldPos(x, y, z));
        }
        
        @Contract("_, _, _ -> this")
        @NotNull
        default Builder absoluteWorldPos(final int x, final int y, final int z) {
            return this.worldPos(BlockNBTComponent.WorldPos.Coordinate.absolute(x), BlockNBTComponent.WorldPos.Coordinate.absolute(y), BlockNBTComponent.WorldPos.Coordinate.absolute(z));
        }
        
        @Contract("_, _, _ -> this")
        @NotNull
        default Builder relativeWorldPos(final int x, final int y, final int z) {
            return this.worldPos(BlockNBTComponent.WorldPos.Coordinate.relative(x), BlockNBTComponent.WorldPos.Coordinate.relative(y), BlockNBTComponent.WorldPos.Coordinate.relative(z));
        }
    }
}
