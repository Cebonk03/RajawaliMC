// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.sign;

import org.jetbrains.annotations.Nullable;
import org.bukkit.DyeColor;
import org.jetbrains.annotations.NotNull;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.adventure.PaperAdventure;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.entity.SignText;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.block.sign.SignSide;

public class CraftSignSide implements SignSide
{
    private List<Component> originalLines;
    private List<Component> lines;
    private SignText signText;
    
    public CraftSignSide(final SignText signText) {
        this.originalLines = null;
        this.lines = null;
        this.signText = signText;
    }
    
    @Override
    public List<Component> lines() {
        this.loadLines();
        return this.lines;
    }
    
    @Override
    public Component line(final int index) throws IndexOutOfBoundsException {
        this.loadLines();
        return this.lines.get(index);
    }
    
    @Override
    public void line(final int index, final Component line) throws IndexOutOfBoundsException {
        Preconditions.checkArgument(line != null, (Object)"Line cannot be null");
        this.loadLines();
        this.lines.set(index, line);
    }
    
    private void loadLines() {
        if (this.lines != null) {
            return;
        }
        this.lines = PaperAdventure.asAdventure(this.signText.getMessages(false));
        this.originalLines = new ArrayList<Component>(this.lines);
    }
    
    @NotNull
    @Override
    public String[] getLines() {
        this.loadLines();
        final Stream<Object> stream = this.lines.stream();
        final LegacyComponentSerializer legacySection = LegacyComponentSerializer.legacySection();
        Objects.requireNonNull(legacySection);
        return stream.map((Function<? super Object, ?>)legacySection::serialize).toArray(String[]::new);
    }
    
    @NotNull
    @Override
    public String getLine(final int index) throws IndexOutOfBoundsException {
        this.loadLines();
        return LegacyComponentSerializer.legacySection().serialize((Component)this.lines.get(index));
    }
    
    @Override
    public void setLine(final int index, @NotNull final String line) throws IndexOutOfBoundsException {
        this.loadLines();
        this.lines.set(index, LegacyComponentSerializer.legacySection().deserialize(line));
    }
    
    @Override
    public boolean isGlowingText() {
        return this.signText.hasGlowingText();
    }
    
    @Override
    public void setGlowingText(final boolean glowing) {
        this.signText = this.signText.setHasGlowingText(glowing);
    }
    
    @Nullable
    @Override
    public DyeColor getColor() {
        return DyeColor.getByWoolData((byte)this.signText.getColor().getId());
    }
    
    @Override
    public void setColor(@NotNull final DyeColor color) {
        this.signText = this.signText.setColor(net.minecraft.world.item.DyeColor.byId(color.getWoolData()));
    }
    
    public SignText applyLegacyStringToSignSide() {
        if (this.lines != null) {
            for (int i = 0; i < this.lines.size(); ++i) {
                final Component component = this.lines.get(i);
                final Component origComp = this.originalLines.get(i);
                if (!component.equals(origComp)) {
                    this.signText = this.signText.setMessage(i, PaperAdventure.asVanilla(component));
                }
            }
        }
        return this.signText;
    }
}
