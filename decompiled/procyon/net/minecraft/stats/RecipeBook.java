// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import net.minecraft.world.inventory.RecipeBookType;

public class RecipeBook
{
    protected final RecipeBookSettings bookSettings;
    
    public RecipeBook() {
        this.bookSettings = new RecipeBookSettings();
    }
    
    public boolean isOpen(final RecipeBookType bookType) {
        return this.bookSettings.isOpen(bookType);
    }
    
    public void setOpen(final RecipeBookType bookType, final boolean _open) {
        this.bookSettings.setOpen(bookType, _open);
    }
    
    public boolean isFiltering(final RecipeBookType bookType) {
        return this.bookSettings.isFiltering(bookType);
    }
    
    public void setFiltering(final RecipeBookType bookType, final boolean filtering) {
        this.bookSettings.setFiltering(bookType, filtering);
    }
    
    public void setBookSettings(final RecipeBookSettings settings) {
        this.bookSettings.replaceFrom(settings);
    }
    
    public RecipeBookSettings getBookSettings() {
        return this.bookSettings;
    }
    
    public void setBookSetting(final RecipeBookType bookType, final boolean _open, final boolean filtering) {
        this.bookSettings.setOpen(bookType, _open);
        this.bookSettings.setFiltering(bookType, filtering);
    }
}
