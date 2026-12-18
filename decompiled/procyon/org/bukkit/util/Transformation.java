// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import java.util.Objects;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import com.google.common.base.Preconditions;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class Transformation
{
    @NotNull
    private final Vector3f translation;
    @NotNull
    private final Quaternionf leftRotation;
    @NotNull
    private final Vector3f scale;
    @NotNull
    private final Quaternionf rightRotation;
    
    public Transformation(@NotNull final Vector3f translation, @NotNull final AxisAngle4f leftRotation, @NotNull final Vector3f scale, @NotNull final AxisAngle4f rightRotation) {
        Preconditions.checkArgument(translation != null, (Object)"translation cannot be null");
        Preconditions.checkArgument(leftRotation != null, (Object)"leftRotation cannot be null");
        Preconditions.checkArgument(scale != null, (Object)"scale cannot be null");
        Preconditions.checkArgument(rightRotation != null, (Object)"rightRotation cannot be null");
        this.translation = new Vector3f(translation);
        this.leftRotation = new Quaternionf(leftRotation);
        this.scale = new Vector3f(scale);
        this.rightRotation = new Quaternionf(rightRotation);
    }
    
    public Transformation(@NotNull final Vector3f translation, @NotNull final Quaternionf leftRotation, @NotNull final Vector3f scale, @NotNull final Quaternionf rightRotation) {
        Preconditions.checkArgument(translation != null, (Object)"translation cannot be null");
        Preconditions.checkArgument(leftRotation != null, (Object)"leftRotation cannot be null");
        Preconditions.checkArgument(scale != null, (Object)"scale cannot be null");
        Preconditions.checkArgument(rightRotation != null, (Object)"rightRotation cannot be null");
        this.translation = new Vector3f(translation);
        this.leftRotation = new Quaternionf(leftRotation);
        this.scale = new Vector3f(scale);
        this.rightRotation = new Quaternionf(rightRotation);
    }
    
    @NotNull
    public Vector3f getTranslation() {
        return this.translation;
    }
    
    @NotNull
    public Quaternionf getLeftRotation() {
        return this.leftRotation;
    }
    
    @NotNull
    public Vector3f getScale() {
        return this.scale;
    }
    
    @NotNull
    public Quaternionf getRightRotation() {
        return this.rightRotation;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 11 * hash + Objects.hashCode(this.translation);
        hash = 11 * hash + Objects.hashCode(this.leftRotation);
        hash = 11 * hash + Objects.hashCode(this.scale);
        hash = 11 * hash + Objects.hashCode(this.rightRotation);
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final Transformation other = (Transformation)obj;
        return Objects.equals(this.translation, other.translation) && Objects.equals(this.leftRotation, other.leftRotation) && Objects.equals(this.scale, other.scale) && Objects.equals(this.rightRotation, other.rightRotation);
    }
    
    @Override
    public String toString() {
        return "Transformation{translation=" + String.valueOf(this.translation) + ", leftRotation=" + String.valueOf(this.leftRotation) + ", scale=" + String.valueOf(this.scale) + ", rightRotation=" + String.valueOf(this.rightRotation);
    }
}
