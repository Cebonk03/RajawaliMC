// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.google.common.base.Preconditions;
import org.bukkit.Color;
import org.bukkit.World;
import java.util.Iterator;
import org.bukkit.util.NumberConversions;
import java.util.Collection;
import com.google.common.collect.Lists;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.List;
import org.bukkit.Particle;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ParticleBuilder implements Cloneable
{
    private Particle particle;
    private List<Player> receivers;
    private Player source;
    private Location location;
    private int count;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private double extra;
    private Object data;
    private boolean force;
    
    public ParticleBuilder(final Particle particle) {
        this.count = 1;
        this.offsetX = 0.0;
        this.offsetY = 0.0;
        this.offsetZ = 0.0;
        this.extra = 1.0;
        this.force = true;
        this.particle = particle;
    }
    
    public ParticleBuilder spawn() {
        if (this.location == null) {
            throw new IllegalStateException("Please specify location for this particle");
        }
        this.location.getWorld().spawnParticle(this.particle, this.receivers, this.source, this.location.getX(), this.location.getY(), this.location.getZ(), this.count, this.offsetX, this.offsetY, this.offsetZ, this.extra, this.data, this.force);
        return this;
    }
    
    public Particle particle() {
        return this.particle;
    }
    
    public ParticleBuilder particle(final Particle particle) {
        this.particle = particle;
        return this;
    }
    
    public List<Player> receivers() {
        return this.receivers;
    }
    
    public boolean hasReceivers() {
        return (this.receivers == null && this.location != null && !this.location.getWorld().getPlayers().isEmpty()) || (this.receivers != null && !this.receivers.isEmpty());
    }
    
    public ParticleBuilder allPlayers() {
        this.receivers = null;
        return this;
    }
    
    public ParticleBuilder receivers(final List<Player> receivers) {
        this.receivers = (List<Player>)((receivers != null) ? Lists.newArrayList((Iterable<?>)receivers) : null);
        return this;
    }
    
    public ParticleBuilder receivers(final Collection<Player> receivers) {
        this.receivers = (List<Player>)((receivers != null) ? Lists.newArrayList((Iterable<?>)receivers) : null);
        return this;
    }
    
    public ParticleBuilder receivers(final Player... receivers) {
        this.receivers = ((receivers != null) ? Lists.newArrayList(receivers) : null);
        return this;
    }
    
    public ParticleBuilder receivers(final int radius) {
        return this.receivers(radius, radius);
    }
    
    public ParticleBuilder receivers(final int radius, final boolean byDistance) {
        if (!byDistance) {
            return this.receivers(radius, radius, radius);
        }
        if (this.location == null) {
            throw new IllegalStateException("Please set location first");
        }
        this.receivers = (List<Player>)Lists.newArrayList();
        for (final Player nearbyPlayer : this.location.getWorld().getNearbyPlayers(this.location, radius, radius, radius)) {
            final Location loc = nearbyPlayer.getLocation();
            final double x = NumberConversions.square(this.location.getX() - loc.getX());
            final double y = NumberConversions.square(this.location.getY() - loc.getY());
            final double z = NumberConversions.square(this.location.getZ() - loc.getZ());
            if (Math.sqrt(x + y + z) > radius) {
                continue;
            }
            this.receivers.add(nearbyPlayer);
        }
        return this;
    }
    
    public ParticleBuilder receivers(final int xzRadius, final int yRadius) {
        return this.receivers(xzRadius, yRadius, xzRadius);
    }
    
    public ParticleBuilder receivers(final int xzRadius, final int yRadius, final boolean byDistance) {
        if (!byDistance) {
            return this.receivers(xzRadius, yRadius, xzRadius);
        }
        if (this.location == null) {
            throw new IllegalStateException("Please set location first");
        }
        this.receivers = (List<Player>)Lists.newArrayList();
        for (final Player nearbyPlayer : this.location.getWorld().getNearbyPlayers(this.location, xzRadius, yRadius, xzRadius)) {
            final Location loc = nearbyPlayer.getLocation();
            if (Math.abs(loc.getY() - this.location.getY()) > yRadius) {
                continue;
            }
            final double x = NumberConversions.square(this.location.getX() - loc.getX());
            final double z = NumberConversions.square(this.location.getZ() - loc.getZ());
            if (x + z > NumberConversions.square(xzRadius)) {
                continue;
            }
            this.receivers.add(nearbyPlayer);
        }
        return this;
    }
    
    public ParticleBuilder receivers(final int xRadius, final int yRadius, final int zRadius) {
        if (this.location == null) {
            throw new IllegalStateException("Please set location first");
        }
        return this.receivers(this.location.getWorld().getNearbyPlayers(this.location, xRadius, yRadius, zRadius));
    }
    
    public Player source() {
        return this.source;
    }
    
    public ParticleBuilder source(final Player source) {
        this.source = source;
        return this;
    }
    
    public Location location() {
        return this.location;
    }
    
    public ParticleBuilder location(final Location location) {
        this.location = location.clone();
        return this;
    }
    
    public ParticleBuilder location(final World world, final double x, final double y, final double z) {
        this.location = new Location(world, x, y, z);
        return this;
    }
    
    public int count() {
        return this.count;
    }
    
    public ParticleBuilder count(final int count) {
        this.count = count;
        return this;
    }
    
    public double offsetX() {
        return this.offsetX;
    }
    
    public double offsetY() {
        return this.offsetY;
    }
    
    public double offsetZ() {
        return this.offsetZ;
    }
    
    public ParticleBuilder offset(final double offsetX, final double offsetY, final double offsetZ) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        return this;
    }
    
    public double extra() {
        return this.extra;
    }
    
    public ParticleBuilder extra(final double extra) {
        this.extra = extra;
        return this;
    }
    
    public <T> T data() {
        return (T)this.data;
    }
    
    public <T> ParticleBuilder data(final T data) {
        this.data = data;
        return this;
    }
    
    public boolean force() {
        return this.force;
    }
    
    public ParticleBuilder force(final boolean force) {
        this.force = force;
        return this;
    }
    
    public ParticleBuilder color(final Color color) {
        if (this.particle.getDataType() == Color.class) {
            return this.data(color);
        }
        return this.color(color, 1.0f);
    }
    
    public ParticleBuilder color(final Color color, final float value) {
        if (this.particle.getDataType() != Particle.DustOptions.class && this.particle.getDataType() != Particle.Spell.class && color != null) {
            throw new IllegalStateException("The combination of Color and float value cannot be set on this particle type.");
        }
        if (color == null) {
            if (this.data instanceof Particle.DustOptions || this.data instanceof Particle.Spell) {
                return this.data((Object)null);
            }
            return this;
        }
        else {
            if (this.particle.getDataType() == Particle.DustOptions.class) {
                return this.data(new Particle.DustOptions(color, value));
            }
            return this.data(new Particle.Spell(color, value));
        }
    }
    
    public ParticleBuilder color(final int r, final int g, final int b) {
        return this.color(Color.fromRGB(r, g, b));
    }
    
    public ParticleBuilder color(final int color) {
        final int alpha = color >> 24 & 0xFF;
        if (alpha == 0) {
            return this.color(Color.fromRGB(color));
        }
        return this.color(Color.fromARGB(color));
    }
    
    public ParticleBuilder color(final int a, final int r, final int g, final int b) {
        return this.color(Color.fromARGB(a, r, g, b));
    }
    
    public ParticleBuilder colorTransition(final Color fromColor, final Color toColor) {
        return this.colorTransition(fromColor, toColor, 1.0f);
    }
    
    public ParticleBuilder colorTransition(final int fromRed, final int fromGreen, final int fromBlue, final int toRed, final int toGreen, final int toBlue) {
        return this.colorTransition(Color.fromRGB(fromRed, fromGreen, fromBlue), Color.fromRGB(toRed, toGreen, toBlue));
    }
    
    public ParticleBuilder colorTransition(final int fromRgb, final int toRgb) {
        return this.colorTransition(Color.fromRGB(fromRgb), Color.fromRGB(toRgb));
    }
    
    public ParticleBuilder colorTransition(final Color fromColor, final Color toColor, final float size) {
        Preconditions.checkArgument(fromColor != null, (Object)"Cannot define color transition with null fromColor.");
        Preconditions.checkArgument(toColor != null, (Object)"Cannot define color transition with null toColor.");
        Preconditions.checkArgument(this.particle() == Particle.DUST_COLOR_TRANSITION, (Object)"Can only define a color transition on particle DUST_COLOR_TRANSITION.");
        return this.data(new Particle.DustTransition(fromColor, toColor, size));
    }
    
    public ParticleBuilder clone() {
        try {
            final ParticleBuilder builder = (ParticleBuilder)super.clone();
            if (this.location != null) {
                builder.location = this.location.clone();
            }
            if (this.receivers != null) {
                builder.receivers = new ObjectArrayList<Player>(this.receivers);
            }
            return builder;
        }
        catch (final CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
