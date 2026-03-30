# Notes

## Minecraft Kinematics

In `net.minecraft.world.entity.LivingEntity#travelInAir`
this code is present:
```java
public static final double DEFAULT_BASE_GRAVITY = 0.08;

private void travelInAir(Vec3 travelVector) {
    BlockPos blockPosBelowThatAffectsMyMovement = this.getBlockPosBelowThatAffectsMyMovement();
    float f = this.onGround() ? this.level().getBlockState(blockPosBelowThatAffectsMyMovement).getBlock().getFriction() : 1.0F;
    
    // Horizontal Friction
    float f1 = f * 0.91F;
    
    /* Inlined 
       - #handleRelativeFrictionAndCalculateMovement,
       - #getFrictionInfluencedSpeed
     */
    float frictionSpeed = this.onGround() ? this.getSpeed() * (0.21600002F / (f * f * f)) : this.getFlyingSpeed();
    this.moveRelative(frictionSpeed, travelVector);
    this.setDeltaMovement(this.handleOnClimbable(this.getDeltaMovement()));
    this.move(MoverType.SELF, this.getDeltaMovement());
    Vec3 vec3 = this.getDeltaMovement();
    if ((super.horizontalCollision || this.jumping) && (this.onClimbable() || super.wasInPowderSnow && PowderSnowBlock.canEntityWalkOnPowderSnow(this))) {
        vec3 = new Vec3(vec3.x, 0.2, vec3.z);
    }
    
    double d = vec3.y;
    /* Omitted: Levitation Handling */
    if (this.level().isClientSide() && !this.level().hasChunkAt(blockPosBelowThatAffectsMyMovement)) {
        if (this.getY() > (double)this.level().getMinY()) {
            d = -0.1;
        } else {
            d = 0.0;
        }
    } else {
        /* Inlined
            - #getEffectiveGravity
            - #getGravity
         */
        boolean flag = this.getDeltaMovement().y <= (double)0.0F;
        float worldGravity = this.isNoGravity() ? (double)0.0F : DEFAULT_BASE_GRAVITY;
        float effectiveGravity = flag && this.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(worldGravity, 0.01) : worldGravity;
        d -= effectiveGravity;
    }

    if (this.shouldDiscardFriction()) {
        this.setDeltaMovement(vec3.x, d, vec3.z);
    } else {
        float f2 = this instanceof FlyingAnimal ? f1 : 0.98F;
        this.setDeltaMovement(vec3.x * (double)f1, d * (double)f2, vec3.z * (double)f1);
    }

}
```

The Physics Calculations are still W.I.P.