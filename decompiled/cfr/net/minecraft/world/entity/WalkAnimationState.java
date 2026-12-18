/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import net.minecraft.util.Mth;

public class WalkAnimationState {
    private float speedOld;
    private float speed;
    private float position;
    private float positionScale = 1.0f;
    private static transient /* synthetic */ String AiaNltwEFy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void update(float movementSpeed, float multiplier, float positionScale) {
        this.speedOld = this.speed;
        this.speed += (movementSpeed - this.speed) * multiplier;
        this.position += this.speed;
        this.positionScale = positionScale;
    }

    public void stop() {
        this.speedOld = 0.0f;
        this.speed = 0.0f;
        this.position = 0.0f;
    }

    public float speed() {
        return this.speed;
    }

    public float speed(float partialTick) {
        return Math.min(Mth.lerp(partialTick, this.speedOld, this.speed), 1.0f);
    }

    public float position() {
        return this.position * this.positionScale;
    }

    public float position(float partialTick) {
        return (this.position - this.speed * (1.0f - partialTick)) * this.positionScale;
    }

    public boolean isMoving() {
        return this.speed > 1.0E-5f;
    }
}

