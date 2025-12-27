/*
 * *
 *  * Copyright (c) 2025 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.content.animation.data;

import com.linearpast.sccore.animation.data.GenericAnimationData;
import com.linearpast.sccore.animation.data.Ride;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
public class AnimationProperties {
    AnimationProperties(ResourceLocation key){
        this.animation = GenericAnimationData.create(key);
    }
    AnimationProperties(ResourceLocation key, String name){
        this.animation = GenericAnimationData.create(key).withName(name);
    }

    public static AnimationProperties create(ResourceLocation key) {
        return new AnimationProperties(key);
    }
    public static AnimationProperties create(ResourceLocation key, String name) {
        return new AnimationProperties(key, name);
    }

    private float jumpModifier = 1.0f;
    private final GenericAnimationData animation;

    private ResourceLocation up;
    private ResourceLocation down;
    private ResourceLocation left;
    private ResourceLocation right;
    private ResourceLocation forward;
    private ResourceLocation back;

    public AnimationProperties withJumpModifier(float jumpModifier) {
        this.jumpModifier = jumpModifier;
        return this;
    }

    public AnimationProperties withAdjacent(
            @Nullable AnimationProperties up,
            @Nullable AnimationProperties down,
            @Nullable AnimationProperties left,
            @Nullable AnimationProperties right,
            @Nullable AnimationProperties forward,
            @Nullable AnimationProperties back
    ) {
        if(up != null) this.up = up.getKey();
        if(down != null) this.down = down.getKey();
        if(left != null) this.left = left.getKey();
        if(right != null) this.right = right.getKey();
        if(forward != null) this.forward = forward.getKey();
        if(back != null) this.back = back.getKey();
        return this;
    }

    public AnimationProperties copyAdjacent(AnimationProperties properties) {
        this.up = properties.up;
        this.down = properties.down;
        this.left = properties.left;
        this.right = properties.right;
        this.forward = properties.forward;
        this.back = properties.back;
        return this;
    }

    public AnimationProperties copyOf(AnimationProperties properties){
        this.animation.withLyingType(properties.animation.getLyingType())
                .withHeightModifier(properties.animation.getHeightModifier())
                .withCamComputePriority(properties.animation.getCamComputePriority())
                .withCamPosOffsetRelative(properties.animation.isCamPosOffsetRelative())
                .withCamPitch(properties.animation.getCamPitch())
                .withCamRoll(properties.animation.getCamRoll())
                .withCamYaw(properties.animation.getCamYaw())
                .withRide(properties.animation.getRide());
        if(!properties.animation.getCamPosOffset().equals(Vec3.ZERO)){
            this.animation.setCamPosOffset(properties.animation.getCamPosOffset());
        }
        this.jumpModifier = properties.jumpModifier;
        return this;
    }

    public AnimationProperties withHeightModifier(float heightModifier) {
        this.animation.withHeightModifier(heightModifier);
        return this;
    }

    public AnimationProperties withCamPosOffset(Vec3 offset) {
        this.animation.setCamPosOffset(offset);
        return this;
    }

    public AnimationProperties withCamPosOffsetRelative(boolean relative) {
        this.animation.withCamPosOffsetRelative(relative);
        return this;
    }

    public AnimationProperties withCamComputePriority(int priority) {
        this.animation.withCamComputePriority(priority);
        return this;
    }

    public AnimationProperties withCamYaw(float camYaw) {
        this.animation.withCamYaw(camYaw);
        return this;
    }

    public AnimationProperties withCamRoll(float camRoll) {
        this.animation.withCamRoll(camRoll);
        return this;
    }

    public AnimationProperties withCamPitch(float camPitch) {
        this.animation.withCamPitch(camPitch);
        return this;
    }

    public AnimationProperties withLyingType(GenericAnimationData.LyingType lyingType) {
        this.animation.withLyingType(lyingType);
        return this;
    }

    public AnimationProperties withRide(Ride ride) {
        this.animation.withRide(ride);
        return this;
    }

    public GenericAnimationData getAnimation() {
        return animation;
    }

    public String getName() {
        return animation.getName();
    }

    public ResourceLocation getKey() {
        return animation.getKey();
    }

    public float getJumpModifier() {
        return jumpModifier;
    }

    public ResourceLocation getUp() {
        return up;
    }

    public ResourceLocation getDown() {
        return down;
    }

    public ResourceLocation getLeft() {
        return left;
    }

    public ResourceLocation getRight() {
        return right;
    }

    public ResourceLocation getForward() {
        return forward;
    }

    public ResourceLocation getBack() {
        return back;
    }
}