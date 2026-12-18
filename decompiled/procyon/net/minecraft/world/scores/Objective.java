// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Objective
{
    private final Scoreboard scoreboard;
    private final String name;
    private final ObjectiveCriteria criteria;
    public Component displayName;
    private Component formattedDisplayName;
    private ObjectiveCriteria.RenderType renderType;
    private boolean displayAutoUpdate;
    private NumberFormat numberFormat;
    
    public Objective(final Scoreboard scoreboard, final String name, final ObjectiveCriteria criteria, final Component displayName, final ObjectiveCriteria.RenderType renderType, final boolean displayAutoUpdate, final NumberFormat numberFormat) {
        this.scoreboard = scoreboard;
        this.name = name;
        this.criteria = criteria;
        this.displayName = displayName;
        this.formattedDisplayName = this.createFormattedDisplayName();
        this.renderType = renderType;
        this.displayAutoUpdate = displayAutoUpdate;
        this.numberFormat = numberFormat;
    }
    
    public Packed pack() {
        return new Packed(this.name, this.criteria, this.displayName, this.renderType, this.displayAutoUpdate, Optional.ofNullable(this.numberFormat));
    }
    
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }
    
    public String getName() {
        return this.name;
    }
    
    public ObjectiveCriteria getCriteria() {
        return this.criteria;
    }
    
    public Component getDisplayName() {
        return this.displayName;
    }
    
    public boolean displayAutoUpdate() {
        return this.displayAutoUpdate;
    }
    
    public NumberFormat numberFormat() {
        return this.numberFormat;
    }
    
    public NumberFormat numberFormatOrDefault(final NumberFormat defaultValue) {
        return Objects.requireNonNullElse(this.numberFormat, defaultValue);
    }
    
    private Component createFormattedDisplayName() {
        return ComponentUtils.wrapInSquareBrackets(this.displayName.copy().withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(Component.literal(this.name)))));
    }
    
    public Component getFormattedDisplayName() {
        return this.formattedDisplayName;
    }
    
    public void setDisplayName(final Component displayName) {
        this.displayName = displayName;
        this.formattedDisplayName = this.createFormattedDisplayName();
        this.scoreboard.onObjectiveChanged(this);
    }
    
    public ObjectiveCriteria.RenderType getRenderType() {
        return this.renderType;
    }
    
    public void setRenderType(final ObjectiveCriteria.RenderType renderType) {
        this.renderType = renderType;
        this.scoreboard.onObjectiveChanged(this);
    }
    
    public void setDisplayAutoUpdate(final boolean displayAutoUpdate) {
        this.displayAutoUpdate = displayAutoUpdate;
        this.scoreboard.onObjectiveChanged(this);
    }
    
    public void setNumberFormat(final NumberFormat numberFormat) {
        this.numberFormat = numberFormat;
        this.scoreboard.onObjectiveChanged(this);
    }
    
    record Packed(String name, ObjectiveCriteria criteria, Component displayName, ObjectiveCriteria.RenderType renderType, boolean displayAutoUpdate, Optional<NumberFormat> numberFormat) {
        public static final Codec<Packed> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("Name").forGetter(Packed::name), ObjectiveCriteria.CODEC.optionalFieldOf("CriteriaName", ObjectiveCriteria.DUMMY).forGetter(Packed::criteria), ComponentSerialization.CODEC.fieldOf("DisplayName").forGetter(Packed::displayName), ObjectiveCriteria.RenderType.CODEC.optionalFieldOf("RenderType", ObjectiveCriteria.RenderType.INTEGER).forGetter(Packed::renderType), Codec.BOOL.optionalFieldOf("display_auto_update", false).forGetter(Packed::displayAutoUpdate), NumberFormatTypes.CODEC.optionalFieldOf("format").forGetter(Packed::numberFormat)).apply(instance, Packed::new));
        }
    }
}
