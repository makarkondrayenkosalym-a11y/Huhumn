package ru.huhumn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public class HumanNpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<Float> HEIGHT_SCALE =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> APPEARANCE_SEED =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GENDER =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);

    public HumanNpcEntity(EntityType<? extends HumanNpcEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            generateIdentity();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HEIGHT_SCALE, 1.0F);
        this.entityData.define(APPEARANCE_SEED, 0);
        this.entityData.define(GENDER, 0);
    }

    private void generateIdentity() {
        this.entityData.set(HEIGHT_SCALE, 0.88F + this.random.nextFloat() * 0.27F);
        this.entityData.set(APPEARANCE_SEED, this.random.nextInt());
        this.entityData.set(GENDER, this.random.nextInt(2));
    }

    public float getHeightScale() {
        return this.entityData.get(HEIGHT_SCALE);
    }

    public int getAppearanceSeed() {
        return this.entityData.get(APPEARANCE_SEED);
    }

    public boolean isFemale() {
        return this.entityData.get(GENDER) == 1;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float widthScale = NpcAppearance.fromSeed(getAppearanceSeed()).bodyType().widthScale();
        return super.getDimensions(pose).scale(widthScale, getHeightScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HEIGHT_SCALE.equals(key) || APPEARANCE_SEED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("HeightScale", getHeightScale());
        tag.putInt("AppearanceSeed", getAppearanceSeed());
        tag.putInt("Gender", this.entityData.get(GENDER));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HeightScale")) this.entityData.set(HEIGHT_SCALE, tag.getFloat("HeightScale"));
        if (tag.contains("AppearanceSeed")) this.entityData.set(APPEARANCE_SEED, tag.getInt("AppearanceSeed"));
        if (tag.contains("Gender")) this.entityData.set(GENDER, tag.getInt("Gender"));
        this.refreshDimensions();
    }
}
