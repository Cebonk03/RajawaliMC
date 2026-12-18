// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Fish;

@NullMarked
public interface SchoolableFish extends Fish
{
    void startFollowing(final SchoolableFish p0);
    
    void stopFollowing();
    
    int getSchoolSize();
    
    int getMaxSchoolSize();
    
    SchoolableFish getSchoolLeader();
}
