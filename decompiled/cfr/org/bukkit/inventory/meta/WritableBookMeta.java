/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import java.util.List;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public interface WritableBookMeta
extends ItemMeta {
    public boolean hasPages();

    @NotNull
    public String getPage(int var1);

    public void setPage(int var1, @NotNull String var2);

    @NotNull
    public List<String> getPages();

    public void setPages(@NotNull List<String> var1);

    public void setPages(String ... var1);

    public void addPage(String ... var1);

    public int getPageCount();

    @Override
    @NotNull
    public WritableBookMeta clone();
}

