// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.advancement;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.Index;
import net.kyori.adventure.translation.Translatable;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface AdvancementDisplay
{
    Frame frame();
    
    Component title();
    
    Component description();
    
    ItemStack icon();
    
    boolean doesShowToast();
    
    boolean doesAnnounceToChat();
    
    boolean isHidden();
    
    NamespacedKey backgroundPath();
    
    Component displayName();
    
    public enum Frame implements Translatable
    {
        CHALLENGE("challenge", (TextColor)NamedTextColor.DARK_PURPLE), 
        GOAL("goal", (TextColor)NamedTextColor.GREEN), 
        TASK("task", (TextColor)NamedTextColor.GREEN);
        
        public static final Index<String, Frame> NAMES;
        private final String name;
        private final TextColor color;
        
        private Frame(final String name, final TextColor color) {
            this.name = name;
            this.color = color;
        }
        
        public TextColor color() {
            return this.color;
        }
        
        @Override
        public String translationKey() {
            return "advancements.toast." + this.name;
        }
        
        static {
            NAMES = Index.create(Frame.class, frame -> frame.name);
        }
    }
}
