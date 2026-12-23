package com.kuronami.mobiconsautofill.generate;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.WalkAnimationState;

import java.lang.reflect.Field;

/**
 * Saves every pose input that would rotate or animate the model, then zeroes
 * them so the capture is a neutral, front-facing, standing snapshot. Restore is
 * always run from a finally block by the caller.
 */
public final class EntityStateSnapshot {
    private static final Field WALK_SPEED_OLD = walkField("speedOld");
    private static final Field WALK_SPEED = walkField("speed");
    private static final Field WALK_POSITION = walkField("position");

    private final LivingEntity entity;
    private final float yRot;
    private final float yRotO;
    private final float xRot;
    private final float xRotO;
    private final float yBodyRot;
    private final float yBodyRotO;
    private final float yHeadRot;
    private final float yHeadRotO;
    private final float attackAnim;
    private final float oAttackAnim;
    private final int swingTime;
    private final int hurtTime;
    private final int hurtDuration;
    private final int deathTime;
    private final int remainingFireTicks;
    private final boolean invisible;
    private final boolean glowing;
    private final Pose pose;
    private final float walkSpeedOld;
    private final float walkSpeed;
    private final float walkPosition;

    public EntityStateSnapshot(LivingEntity entity) {
        this.entity = entity;
        this.yRot = entity.getYRot();
        this.yRotO = entity.yRotO;
        this.xRot = entity.getXRot();
        this.xRotO = entity.xRotO;
        this.yBodyRot = entity.yBodyRot;
        this.yBodyRotO = entity.yBodyRotO;
        this.yHeadRot = entity.yHeadRot;
        this.yHeadRotO = entity.yHeadRotO;
        this.attackAnim = entity.attackAnim;
        this.oAttackAnim = entity.oAttackAnim;
        this.swingTime = entity.swingTime;
        this.hurtTime = entity.hurtTime;
        this.hurtDuration = entity.hurtDuration;
        this.deathTime = entity.deathTime;
        this.remainingFireTicks = entity.getRemainingFireTicks();
        this.invisible = entity.isInvisible();
        this.glowing = entity.isCurrentlyGlowing();
        this.pose = entity.getPose();
        WalkAnimationState walk = entity.walkAnimation;
        this.walkSpeedOld = read(WALK_SPEED_OLD, walk, 0.0F);
        this.walkSpeed = read(WALK_SPEED, walk, 0.0F);
        this.walkPosition = read(WALK_POSITION, walk, 0.0F);
    }

    public void apply() {
        entity.setYRot(0.0F);
        entity.setXRot(0.0F);
        entity.yRotO = 0.0F;
        entity.xRotO = 0.0F;
        entity.yBodyRot = 0.0F;
        entity.yBodyRotO = 0.0F;
        entity.yHeadRot = 0.0F;
        entity.yHeadRotO = 0.0F;
        entity.attackAnim = 0.0F;
        entity.oAttackAnim = 0.0F;
        entity.swingTime = 0;
        entity.hurtTime = 0;
        entity.hurtDuration = 0;
        entity.deathTime = 0;
        entity.setRemainingFireTicks(0);
        entity.setInvisible(false);
        entity.setGlowingTag(false);
        entity.setPose(Pose.STANDING);
        WalkAnimationState walk = entity.walkAnimation;
        write(WALK_SPEED_OLD, walk, 0.0F);
        write(WALK_SPEED, walk, 0.0F);
        write(WALK_POSITION, walk, 0.0F);
    }

    public void restore() {
        entity.setYRot(yRot);
        entity.setXRot(xRot);
        entity.yRotO = yRotO;
        entity.xRotO = xRotO;
        entity.yBodyRot = yBodyRot;
        entity.yBodyRotO = yBodyRotO;
        entity.yHeadRot = yHeadRot;
        entity.yHeadRotO = yHeadRotO;
        entity.attackAnim = attackAnim;
        entity.oAttackAnim = oAttackAnim;
        entity.swingTime = swingTime;
        entity.hurtTime = hurtTime;
        entity.hurtDuration = hurtDuration;
        entity.deathTime = deathTime;
        entity.setRemainingFireTicks(remainingFireTicks);
        entity.setInvisible(invisible);
        entity.setGlowingTag(glowing);
        entity.setPose(pose);
        WalkAnimationState walk = entity.walkAnimation;
        write(WALK_SPEED_OLD, walk, walkSpeedOld);
        write(WALK_SPEED, walk, walkSpeed);
        write(WALK_POSITION, walk, walkPosition);
    }

    private static Field walkField(String name) {
        try {
            Field field = WalkAnimationState.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static float read(Field field, WalkAnimationState walk, float fallback) {
        if (field == null) {
            return fallback;
        }
        try {
            return field.getFloat(walk);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void write(Field field, WalkAnimationState walk, float value) {
        if (field == null) {
            return;
        }
        try {
            field.setFloat(walk, value);
        } catch (Throwable ignored) {
        }
    }
}
