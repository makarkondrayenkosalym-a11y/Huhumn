package ru.huhumn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

/** A short-lived, visible body left behind when a Huhumn resident dies. */
public final class HumanCorpseEntity extends HumanNpcEntity {
    public static final int DEFAULT_LIFETIME_TICKS = 6000;
    private static final int MAX_DISCOVERERS = 64;
    private int lifetimeTicks = DEFAULT_LIFETIME_TICKS;
    private final Set<UUID> discoverers = new HashSet<>();
    private boolean publicNoticeClaimed;
    private UUID cleanupWorker;
    private long cleanupClaimUntil = Long.MIN_VALUE;

    public HumanCorpseEntity(EntityType<? extends HumanCorpseEntity> type, Level level) {
        super(type, level);
        setNoAi(true); setInvulnerable(true); setSilent(true);
        setPersistenceRequired(); setPose(Pose.SWIMMING);
    }
    @Override protected void registerGoals() { }
    @Override public boolean isCorpse() { return true; }
    @Override protected void tickCorpseState() {
        setNoAi(true);
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        if (lifetimeTicks > 0) lifetimeTicks--;
        if (lifetimeTicks <= 0) discard();
    }
    @Override
    public void copyIdentityFrom(HumanNpcEntity source) {
        if (source == null || level().isClientSide) return;
        super.copyIdentityFrom(source);
        setHealth(1.0F); setPose(Pose.SWIMMING); setPersistenceRequired();
        setNoAi(true); setInvulnerable(true); setSilent(true);
        setItemSlot(EquipmentSlot.MAINHAND, source.getMainHandItem().copy());
        setItemSlot(EquipmentSlot.OFFHAND, source.getOffhandItem().copy());
    }
    public boolean hasBeenDiscoveredBy(UUID resident) { return resident != null && discoverers.contains(resident); }
    public void markDiscoveredBy(UUID resident) {
        if (resident == null || discoverers.contains(resident)) return;
        if (discoverers.size() >= MAX_DISCOVERERS) {
            Iterator<UUID> iterator = discoverers.iterator();
            if (iterator.hasNext()) { iterator.next(); iterator.remove(); }
        }
        discoverers.add(resident);
    }
    public boolean claimPublicNotice() {
        if (publicNoticeClaimed) return false;
        publicNoticeClaimed = true;
        return true;
    }
    public boolean tryClaimCleanup(UUID worker, long now) {
        if (worker == null) return false;
        if (cleanupWorker != null && cleanupClaimUntil > now && !cleanupWorker.equals(worker)) return false;
        cleanupWorker = worker; cleanupClaimUntil = now + 120L; return true;
    }
    public void releaseCleanupClaim(UUID worker) {
        if (worker != null && worker.equals(cleanupWorker)) {
            cleanupClaimUntil = Long.MIN_VALUE; cleanupWorker = null;
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CorpseLifetimeTicks", lifetimeTicks);
        tag.putBoolean("CorpsePublicNoticeClaimed", publicNoticeClaimed);
        ListTag seen = new ListTag();
        for (UUID discoverer : discoverers) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Resident", discoverer);
            seen.add(entry);
        }
        tag.put("CorpseDiscoverers", seen);
        if (cleanupWorker != null) {
            tag.putUUID("CorpseCleanupWorker", cleanupWorker);
            tag.putLong("CorpseCleanupClaimUntil", cleanupClaimUntil);
        }
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        lifetimeTicks = tag.contains("CorpseLifetimeTicks")
                ? Math.max(0, Math.min(DEFAULT_LIFETIME_TICKS, tag.getInt("CorpseLifetimeTicks")))
                : DEFAULT_LIFETIME_TICKS;
        publicNoticeClaimed = tag.getBoolean("CorpsePublicNoticeClaimed");
        discoverers.clear();
        if (tag.contains("CorpseDiscoverers", Tag.TAG_LIST)) {
            ListTag seen = tag.getList("CorpseDiscoverers", Tag.TAG_COMPOUND);
            for (int i = 0; i < seen.size() && discoverers.size() < MAX_DISCOVERERS; i++) {
                CompoundTag entry = seen.getCompound(i);
                if (entry.hasUUID("Resident")) discoverers.add(entry.getUUID("Resident"));
            }
        }
        cleanupWorker = tag.hasUUID("CorpseCleanupWorker") ? tag.getUUID("CorpseCleanupWorker") : null;
        cleanupClaimUntil = tag.getLong("CorpseCleanupClaimUntil");
        setNoAi(true); setInvulnerable(true); setSilent(true); setPose(Pose.SWIMMING);
    }
}
