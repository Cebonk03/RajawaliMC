// 
// Decompiled by Procyon v0.6.0
// 

package net.md_5.bungee.api.chat;

import lombok.Generated;
import java.util.ArrayList;
import java.awt.Color;
import net.md_5.bungee.api.ChatColor;
import java.util.Iterator;
import java.util.List;

@Deprecated
public abstract class BaseComponent
{
    @Deprecated
    BaseComponent parent;
    @Deprecated
    private ComponentStyle style;
    @Deprecated
    private String insertion;
    @Deprecated
    private List<BaseComponent> extra;
    @Deprecated
    private ClickEvent clickEvent;
    @Deprecated
    private HoverEvent hoverEvent;
    @Deprecated
    private transient boolean reset;
    
    @Deprecated
    public BaseComponent() {
        this.style = new ComponentStyle();
    }
    
    @Deprecated
    BaseComponent(final BaseComponent old) {
        this.style = new ComponentStyle();
        this.copyFormatting(old, ComponentBuilder.FormatRetention.ALL, true);
        if (old.getExtra() != null) {
            for (final BaseComponent extra : old.getExtra()) {
                this.addExtra(extra.duplicate());
            }
        }
    }
    
    @Deprecated
    public void copyFormatting(final BaseComponent component) {
        this.copyFormatting(component, ComponentBuilder.FormatRetention.ALL, true);
    }
    
    @Deprecated
    public void copyFormatting(final BaseComponent component, final boolean replace) {
        this.copyFormatting(component, ComponentBuilder.FormatRetention.ALL, replace);
    }
    
    @Deprecated
    public void copyFormatting(final BaseComponent component, final ComponentBuilder.FormatRetention retention, final boolean replace) {
        if (retention == ComponentBuilder.FormatRetention.EVENTS || retention == ComponentBuilder.FormatRetention.ALL) {
            if (replace || this.clickEvent == null) {
                this.setClickEvent(component.getClickEvent());
            }
            if (replace || this.hoverEvent == null) {
                this.setHoverEvent(component.getHoverEvent());
            }
        }
        if (retention == ComponentBuilder.FormatRetention.FORMATTING || retention == ComponentBuilder.FormatRetention.ALL) {
            if (replace || !this.style.hasColor()) {
                this.setColor(component.getColorRaw());
            }
            if (replace || !this.style.hasShadowColor()) {
                this.setShadowColor(component.getShadowColorRaw());
            }
            if (replace || !this.style.hasFont()) {
                this.setFont(component.getFontRaw());
            }
            if (replace || this.style.isBoldRaw() == null) {
                this.setBold(component.isBoldRaw());
            }
            if (replace || this.style.isItalicRaw() == null) {
                this.setItalic(component.isItalicRaw());
            }
            if (replace || this.style.isUnderlinedRaw() == null) {
                this.setUnderlined(component.isUnderlinedRaw());
            }
            if (replace || this.style.isStrikethroughRaw() == null) {
                this.setStrikethrough(component.isStrikethroughRaw());
            }
            if (replace || this.style.isObfuscatedRaw() == null) {
                this.setObfuscated(component.isObfuscatedRaw());
            }
            if (replace || this.insertion == null) {
                this.setInsertion(component.getInsertion());
            }
        }
    }
    
    @Deprecated
    public void retain(final ComponentBuilder.FormatRetention retention) {
        if (retention == ComponentBuilder.FormatRetention.FORMATTING || retention == ComponentBuilder.FormatRetention.NONE) {
            this.setClickEvent(null);
            this.setHoverEvent(null);
        }
        if (retention == ComponentBuilder.FormatRetention.EVENTS || retention == ComponentBuilder.FormatRetention.NONE) {
            this.setColor(null);
            this.setShadowColor(null);
            this.setBold(null);
            this.setItalic(null);
            this.setUnderlined(null);
            this.setStrikethrough(null);
            this.setObfuscated(null);
            this.setInsertion(null);
        }
    }
    
    @Deprecated
    public abstract BaseComponent duplicate();
    
    @Deprecated
    public BaseComponent duplicateWithoutFormatting() {
        final BaseComponent component = this.duplicate();
        component.retain(ComponentBuilder.FormatRetention.NONE);
        return component;
    }
    
    @Deprecated
    public static String toLegacyText(final BaseComponent... components) {
        final StringBuilder builder = new StringBuilder();
        for (final BaseComponent msg : components) {
            builder.append(msg.toLegacyText());
        }
        return builder.toString();
    }
    
    @Deprecated
    public static String toPlainText(final BaseComponent... components) {
        final StringBuilder builder = new StringBuilder();
        for (final BaseComponent msg : components) {
            builder.append(msg.toPlainText());
        }
        return builder.toString();
    }
    
    @Deprecated
    public void setStyle(final ComponentStyle style) {
        this.style = ((style != null) ? style.clone() : new ComponentStyle());
    }
    
    @Deprecated
    public void setColor(final ChatColor color) {
        this.style.setColor(color);
    }
    
    @Deprecated
    public ChatColor getColor() {
        if (this.style.hasColor()) {
            return this.style.getColor();
        }
        if (this.parent == null) {
            return ChatColor.WHITE;
        }
        return this.parent.getColor();
    }
    
    @Deprecated
    public ChatColor getColorRaw() {
        return this.style.getColor();
    }
    
    @Deprecated
    public void setShadowColor(final Color color) {
        this.style.setShadowColor(color);
    }
    
    @Deprecated
    public Color getShadowColor() {
        if (this.style.hasShadowColor()) {
            return this.style.getShadowColor();
        }
        if (this.parent == null) {
            return null;
        }
        return this.parent.getShadowColor();
    }
    
    @Deprecated
    public Color getShadowColorRaw() {
        return this.style.getShadowColor();
    }
    
    @Deprecated
    public void setFont(final String font) {
        this.style.setFont(font);
    }
    
    @Deprecated
    public String getFont() {
        if (this.style.hasFont()) {
            return this.style.getFont();
        }
        if (this.parent == null) {
            return null;
        }
        return this.parent.getFont();
    }
    
    @Deprecated
    public String getFontRaw() {
        return this.style.getFont();
    }
    
    @Deprecated
    public void setBold(final Boolean bold) {
        this.style.setBold(bold);
    }
    
    @Deprecated
    public boolean isBold() {
        if (this.style.isBoldRaw() == null) {
            return this.parent != null && this.parent.isBold();
        }
        return this.style.isBold();
    }
    
    @Deprecated
    public Boolean isBoldRaw() {
        return this.style.isBoldRaw();
    }
    
    @Deprecated
    public void setItalic(final Boolean italic) {
        this.style.setItalic(italic);
    }
    
    @Deprecated
    public boolean isItalic() {
        if (this.style.isItalicRaw() == null) {
            return this.parent != null && this.parent.isItalic();
        }
        return this.style.isItalic();
    }
    
    @Deprecated
    public Boolean isItalicRaw() {
        return this.style.isItalicRaw();
    }
    
    @Deprecated
    public void setUnderlined(final Boolean underlined) {
        this.style.setUnderlined(underlined);
    }
    
    @Deprecated
    public boolean isUnderlined() {
        if (this.style.isUnderlinedRaw() == null) {
            return this.parent != null && this.parent.isUnderlined();
        }
        return this.style.isUnderlined();
    }
    
    @Deprecated
    public Boolean isUnderlinedRaw() {
        return this.style.isUnderlinedRaw();
    }
    
    @Deprecated
    public void setStrikethrough(final Boolean strikethrough) {
        this.style.setStrikethrough(strikethrough);
    }
    
    @Deprecated
    public boolean isStrikethrough() {
        if (this.style.isStrikethroughRaw() == null) {
            return this.parent != null && this.parent.isStrikethrough();
        }
        return this.style.isStrikethrough();
    }
    
    @Deprecated
    public Boolean isStrikethroughRaw() {
        return this.style.isStrikethroughRaw();
    }
    
    @Deprecated
    public void setObfuscated(final Boolean obfuscated) {
        this.style.setObfuscated(obfuscated);
    }
    
    @Deprecated
    public boolean isObfuscated() {
        if (this.style.isObfuscatedRaw() == null) {
            return this.parent != null && this.parent.isObfuscated();
        }
        return this.style.isObfuscated();
    }
    
    @Deprecated
    public Boolean isObfuscatedRaw() {
        return this.style.isObfuscatedRaw();
    }
    
    @Deprecated
    public void applyStyle(final ComponentStyle style) {
        if (style.hasColor()) {
            this.setColor(style.getColor());
        }
        if (style.hasShadowColor()) {
            this.setShadowColor(style.getShadowColor());
        }
        if (style.hasFont()) {
            this.setFont(style.getFont());
        }
        if (style.isBoldRaw() != null) {
            this.setBold(style.isBoldRaw());
        }
        if (style.isItalicRaw() != null) {
            this.setItalic(style.isItalicRaw());
        }
        if (style.isUnderlinedRaw() != null) {
            this.setUnderlined(style.isUnderlinedRaw());
        }
        if (style.isStrikethroughRaw() != null) {
            this.setStrikethrough(style.isStrikethroughRaw());
        }
        if (style.isObfuscatedRaw() != null) {
            this.setObfuscated(style.isObfuscatedRaw());
        }
    }
    
    @Deprecated
    public void setExtra(final List<BaseComponent> components) {
        for (final BaseComponent component : components) {
            component.parent = this;
        }
        this.extra = components;
    }
    
    @Deprecated
    public void addExtra(final String text) {
        this.addExtra(new TextComponent(text));
    }
    
    @Deprecated
    public void addExtra(final BaseComponent component) {
        if (this.extra == null) {
            this.extra = new ArrayList<BaseComponent>();
        }
        component.parent = this;
        this.extra.add(component);
    }
    
    @Deprecated
    public boolean hasStyle() {
        return !this.style.isEmpty();
    }
    
    @Deprecated
    public boolean hasFormatting() {
        return this.hasStyle() || this.insertion != null || this.hoverEvent != null || this.clickEvent != null;
    }
    
    @Deprecated
    public String toPlainText() {
        final StringBuilder builder = new StringBuilder();
        this.toPlainText(builder);
        return builder.toString();
    }
    
    @Deprecated
    void toPlainText(final StringBuilder builder) {
        if (this.extra != null) {
            for (final BaseComponent e : this.extra) {
                e.toPlainText(builder);
            }
        }
    }
    
    @Deprecated
    public String toLegacyText() {
        final StringBuilder builder = new StringBuilder();
        this.toLegacyText(builder);
        return builder.toString();
    }
    
    @Deprecated
    void toLegacyText(final StringBuilder builder) {
        if (this.extra != null) {
            for (final BaseComponent e : this.extra) {
                e.toLegacyText(builder);
            }
        }
    }
    
    @Deprecated
    void addFormat(final StringBuilder builder) {
        builder.append(this.getColor());
        if (this.isBold()) {
            builder.append(ChatColor.BOLD);
        }
        if (this.isItalic()) {
            builder.append(ChatColor.ITALIC);
        }
        if (this.isUnderlined()) {
            builder.append(ChatColor.UNDERLINE);
        }
        if (this.isStrikethrough()) {
            builder.append(ChatColor.STRIKETHROUGH);
        }
        if (this.isObfuscated()) {
            builder.append(ChatColor.MAGIC);
        }
    }
    
    @Deprecated
    @Generated
    public void setInsertion(final String insertion) {
        this.insertion = insertion;
    }
    
    @Deprecated
    @Generated
    public void setClickEvent(final ClickEvent clickEvent) {
        this.clickEvent = clickEvent;
    }
    
    @Deprecated
    @Generated
    public void setHoverEvent(final HoverEvent hoverEvent) {
        this.hoverEvent = hoverEvent;
    }
    
    @Deprecated
    @Generated
    public void setReset(final boolean reset) {
        this.reset = reset;
    }
    
    @Deprecated
    @Generated
    @Override
    public String toString() {
        return "BaseComponent(style=" + this.getStyle() + ", insertion=" + this.getInsertion() + ", extra=" + this.getExtra() + ", clickEvent=" + this.getClickEvent() + ", hoverEvent=" + this.getHoverEvent() + ", reset=" + this.isReset() + ")";
    }
    
    @Deprecated
    @Generated
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BaseComponent)) {
            return false;
        }
        final BaseComponent other = (BaseComponent)o;
        if (!other.canEqual(this)) {
            return false;
        }
        final Object this$style = this.getStyle();
        final Object other$style = other.getStyle();
        Label_0065: {
            if (this$style == null) {
                if (other$style == null) {
                    break Label_0065;
                }
            }
            else if (this$style.equals(other$style)) {
                break Label_0065;
            }
            return false;
        }
        final Object this$insertion = this.getInsertion();
        final Object other$insertion = other.getInsertion();
        Label_0102: {
            if (this$insertion == null) {
                if (other$insertion == null) {
                    break Label_0102;
                }
            }
            else if (this$insertion.equals(other$insertion)) {
                break Label_0102;
            }
            return false;
        }
        final Object this$extra = this.getExtra();
        final Object other$extra = other.getExtra();
        Label_0139: {
            if (this$extra == null) {
                if (other$extra == null) {
                    break Label_0139;
                }
            }
            else if (this$extra.equals(other$extra)) {
                break Label_0139;
            }
            return false;
        }
        final Object this$clickEvent = this.getClickEvent();
        final Object other$clickEvent = other.getClickEvent();
        Label_0176: {
            if (this$clickEvent == null) {
                if (other$clickEvent == null) {
                    break Label_0176;
                }
            }
            else if (this$clickEvent.equals(other$clickEvent)) {
                break Label_0176;
            }
            return false;
        }
        final Object this$hoverEvent = this.getHoverEvent();
        final Object other$hoverEvent = other.getHoverEvent();
        if (this$hoverEvent == null) {
            if (other$hoverEvent == null) {
                return true;
            }
        }
        else if (this$hoverEvent.equals(other$hoverEvent)) {
            return true;
        }
        return false;
    }
    
    @Deprecated
    @Generated
    protected boolean canEqual(final Object other) {
        return other instanceof BaseComponent;
    }
    
    @Deprecated
    @Generated
    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $style = this.getStyle();
        result = result * 59 + (($style == null) ? 43 : $style.hashCode());
        final Object $insertion = this.getInsertion();
        result = result * 59 + (($insertion == null) ? 43 : $insertion.hashCode());
        final Object $extra = this.getExtra();
        result = result * 59 + (($extra == null) ? 43 : $extra.hashCode());
        final Object $clickEvent = this.getClickEvent();
        result = result * 59 + (($clickEvent == null) ? 43 : $clickEvent.hashCode());
        final Object $hoverEvent = this.getHoverEvent();
        result = result * 59 + (($hoverEvent == null) ? 43 : $hoverEvent.hashCode());
        return result;
    }
    
    @Deprecated
    @Generated
    public ComponentStyle getStyle() {
        return this.style;
    }
    
    @Deprecated
    @Generated
    public String getInsertion() {
        return this.insertion;
    }
    
    @Deprecated
    @Generated
    public List<BaseComponent> getExtra() {
        return this.extra;
    }
    
    @Deprecated
    @Generated
    public ClickEvent getClickEvent() {
        return this.clickEvent;
    }
    
    @Deprecated
    @Generated
    public HoverEvent getHoverEvent() {
        return this.hoverEvent;
    }
    
    @Deprecated
    @Generated
    public boolean isReset() {
        return this.reset;
    }
}
