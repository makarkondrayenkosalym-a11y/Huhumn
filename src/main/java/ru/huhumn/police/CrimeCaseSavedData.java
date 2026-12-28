package ru.huhumn.police;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.huhumn.entity.HumanCorpseEntity;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

/** Persistent, bounded police casebook stored in the overworld data store. */
public final class CrimeCaseSavedData extends SavedData {
    private static final String DATA_NAME = "huhumn_crime_cases";
    private static final int MAX_CASES = 128;
    private static final int MAX_WITNESSES_PER_CASE = 12;
    private final List<CaseRecord> cases = new ArrayList<>();
    private int nextCaseId = 1;

    public static CrimeCaseSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                CrimeCaseSavedData::load, CrimeCaseSavedData::new, DATA_NAME);
    }

    private static CrimeCaseSavedData load(CompoundTag tag) {
        CrimeCaseSavedData data = new CrimeCaseSavedData();
        data.nextCaseId = Math.max(1, tag.getInt("NextCaseId"));
        if (tag.contains("CaseFiles", Tag.TAG_LIST)) {
            ListTag list = tag.getList("CaseFiles", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size() && data.cases.size() < MAX_CASES; i++) {
                CompoundTag entry = list.getCompound(i);
                int id = entry.getInt("Id");
                if (id <= 0) continue;
                CaseRecord record = new CaseRecord(id, entry.getString("Dimension"),
                        entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"),
                        safeCrimeType(entry.getString("CrimeType")), entry.getString("VictimName"),
                        entry.hasUUID("Suspect") ? entry.getUUID("Suspect") : null,
                        entry.getString("SuspectName"), entry.getLong("ReportedAt"),
                        entry.getBoolean("IdentifiedWitness"), entry.getBoolean("BodyLocated"),
                        entry.getBoolean("SceneExamined"), entry.getBoolean("Closed"),
                        entry.getString("CloseReason"), Math.max(0, Math.min(6, entry.getInt("Officers"))));
                ListTag witnessList = entry.getList("Witnesses", Tag.TAG_COMPOUND);
                for (int w = 0; w < witnessList.size() && record.witnessStatements.size() < MAX_WITNESSES_PER_CASE; w++) {
                    CompoundTag witnessTag = witnessList.getCompound(w);
                    if (!witnessTag.hasUUID("WitnessId")) continue;
                    record.addWitnessStatement(new WitnessStatement(
                            witnessTag.getUUID("WitnessId"), witnessTag.getString("Name"),
                            witnessTag.getBoolean("IdentifiedSuspect"),
                            clamp(witnessTag.getInt("Reliability"), 0, 100),
                            Math.max(0L, witnessTag.getLong("RecordedAt"))));
                }
                data.cases.add(record);
            }
        }
        if (!data.cases.isEmpty()) {
            int largestId = data.cases.stream().mapToInt(CaseRecord::getId).max().orElse(0);
            if (data.nextCaseId <= largestId && largestId < Integer.MAX_VALUE) data.nextCaseId = largestId + 1;
        }
        return data;
    }

    /** Opens a case from an identified or anonymous witness report. */
    public int createCase(ServerLevel level, Vec3 scene, String crimeType,
                          Player suspect, boolean identifiedWitness) {
        if (scene == null) return 0;
        int id = nextCaseId++;
        if (nextCaseId <= 0) nextCaseId = 1;
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(scene);
        HumanCorpseEntity body = findBody(level, scene, 8.0D);
        UUID suspectId = suspect != null && identifiedWitness ? suspect.getUUID() : null;
        String suspectName = suspectId == null ? "" : suspect.getGameProfile().getName();
        cases.add(new CaseRecord(id, level.dimension().location().toString(),
                pos.getX(), pos.getY(), pos.getZ(), safeCrimeType(crimeType),
                body == null ? "" : body.getNpcName(), suspectId, suspectName,
                level.getGameTime(), identifiedWitness && suspectId != null,
                body != null, false, false, "", 0));
        trimCases();
        setDirty();
        return id;
    }

    /** Adds bounded first-hand witness accounts to a case without changing its suspect identity. */
    public int addWitnessStatements(int caseId, List<HumanNpcEntity> witnesses,
                                    List<HumanNpcEntity> identifyingWitnesses, Vec3 scene) {
        CaseRecord record = find(caseId);
        if (record == null || record.closed || witnesses == null || witnesses.isEmpty() || scene == null) return 0;
        Set<UUID> identified = new HashSet<>();
        if (identifyingWitnesses != null) {
            for (HumanNpcEntity witness : identifyingWitnesses) {
                if (witness != null) identified.add(witness.getUUID());
            }
        }
        int added = 0;
        for (HumanNpcEntity witness : witnesses) {
            if (witness == null || !witness.isAlive() || witness.isPoliceOfficer()) continue;
            double distance = Math.sqrt(witness.distanceToSqr(scene));
            int clarity = 100 - (int) Math.round(distance * 3.2D);
            int brightness = witness.level().getMaxLocalRawBrightness(witness.blockPosition());
            if (brightness < 4) clarity -= 30;
            else if (brightness < 7) clarity -= 18;
            else if (brightness < 11) clarity -= 8;
            boolean identifiedSuspect = identified.contains(witness.getUUID());
            if (identifiedSuspect) clarity = Math.max(clarity, 85);
            clarity = clamp(clarity, 5, 100);
            String name = witness.getNpcName();
            if (name.length() > 64) name = name.substring(0, 64);
            if (record.addWitnessStatement(new WitnessStatement(witness.getUUID(), name,
                    identifiedSuspect, clarity, witness.level().getGameTime()))) added++;
        }
        if (added > 0) setDirty();
        return added;
    }

    public void markDispatched(int caseId, int officerCount) {
        CaseRecord record = find(caseId);
        if (record == null || record.closed) return;
        record.officersDispatched = Math.max(record.officersDispatched, Math.max(0, Math.min(6, officerCount)));
        setDirty();
    }

    /** Called after an officer reaches a reported scene and spends time examining it. */
    public boolean markSceneExamined(ServerLevel level, int caseId) {
        CaseRecord record = find(caseId);
        if (record == null || record.closed
                || !record.dimension.equals(level.dimension().location().toString())) return false;
        Vec3 center = new Vec3(record.x + 0.5D, record.y + 0.5D, record.z + 0.5D);
        if (!record.bodyLocated && findBody(level, center, 10.0D) != null) record.bodyLocated = true;
        record.sceneExamined = true;
        setDirty();
        return true;
    }

    /** Arrests close only files that actually name the arrested player as the suspect. */
    public int closeCasesForSuspect(UUID suspect, String reason) {
        if (suspect == null) return 0;
        int closed = 0;
        for (CaseRecord record : cases) {
            if (!record.closed && suspect.equals(record.suspectId)) {
                record.closed = true;
                record.closeReason = reason == null ? "resolved" : reason;
                closed++;
            }
        }
        if (closed > 0) setDirty();
        return closed;
    }

    public CaseRecord getCase(int caseId) { return find(caseId); }

    public List<CaseRecord> getRecent(ServerLevel level, int limit) {
        String dimension = level.dimension().location().toString();
        List<CaseRecord> result = new ArrayList<>();
        for (int i = cases.size() - 1; i >= 0 && result.size() < Math.max(1, Math.min(20, limit)); i--) {
            CaseRecord record = cases.get(i);
            if (record.dimension.equals(dimension)) result.add(record);
        }
        return Collections.unmodifiableList(result);
    }

    public int countOpen(ServerLevel level) {
        String dimension = level.dimension().location().toString();
        int count = 0;
        for (CaseRecord record : cases) {
            if (!record.closed && record.dimension.equals(dimension)) count++;
        }
        return count;
    }

    private CaseRecord find(int caseId) {
        if (caseId <= 0) return null;
        for (int i = cases.size() - 1; i >= 0; i--) {
            CaseRecord record = cases.get(i);
            if (record.id == caseId) return record;
        }
        return null;
    }

    private void trimCases() {
        while (cases.size() > MAX_CASES) {
            int removable = -1;
            for (int i = 0; i < cases.size(); i++) {
                if (cases.get(i).closed) { removable = i; break; }
            }
            cases.remove(removable >= 0 ? removable : 0);
        }
    }

    private static HumanCorpseEntity findBody(ServerLevel level, Vec3 center, double radius) {
        AABB area = new AABB(center.x - radius, center.y - 6.0D, center.z - radius,
                center.x + radius, center.y + 6.0D, center.z + radius);
        return level.getEntitiesOfClass(HumanCorpseEntity.class, area,
                        body -> body.isAlive() && body.distanceToSqr(center) <= radius * radius * 2.0D)
                .stream().min((a, b) -> Double.compare(a.distanceToSqr(center), b.distanceToSqr(center)))
                .orElse(null);
    }

    private static String safeCrimeType(String type) {
        if ("assault".equals(type) || "robbery".equals(type)
                || "threat".equals(type) || "murder".equals(type)) return type;
        return "incident";
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("NextCaseId", nextCaseId);
        ListTag list = new ListTag();
        for (CaseRecord record : cases) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("Id", record.id);
            entry.putString("Dimension", record.dimension);
            entry.putInt("X", record.x); entry.putInt("Y", record.y); entry.putInt("Z", record.z);
            entry.putString("CrimeType", record.crimeType);
            entry.putString("VictimName", record.victimName);
            if (record.suspectId != null) entry.putUUID("Suspect", record.suspectId);
            entry.putString("SuspectName", record.suspectName);
            entry.putLong("ReportedAt", record.reportedAt);
            entry.putBoolean("IdentifiedWitness", record.identifiedWitness);
            entry.putBoolean("BodyLocated", record.bodyLocated);
            entry.putBoolean("SceneExamined", record.sceneExamined);
            entry.putBoolean("Closed", record.closed);
            entry.putString("CloseReason", record.closeReason);
            entry.putInt("Officers", record.officersDispatched);
            ListTag witnessList = new ListTag();
            for (WitnessStatement witness : record.witnessStatements) {
                CompoundTag witnessTag = new CompoundTag();
                witnessTag.putUUID("WitnessId", witness.uuid);
                witnessTag.putString("Name", witness.name);
                witnessTag.putBoolean("IdentifiedSuspect", witness.identifiedSuspect);
                witnessTag.putInt("Reliability", witness.reliability);
                witnessTag.putLong("RecordedAt", witness.recordedAt);
                witnessList.add(witnessTag);
            }
            entry.put("Witnesses", witnessList);
            list.add(entry);
        }
        tag.put("CaseFiles", list);
        return tag;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class WitnessStatement {
        private final UUID uuid;
        private final String name;
        private final boolean identifiedSuspect;
        private final int reliability;
        private final long recordedAt;

        private WitnessStatement(UUID uuid, String name, boolean identifiedSuspect,
                                 int reliability, long recordedAt) {
            this.uuid = uuid;
            String safeName = name == null ? "Unknown" : name;
            this.name = safeName.length() > 64 ? safeName.substring(0, 64) : safeName;
            this.identifiedSuspect = identifiedSuspect;
            this.reliability = clamp(reliability, 0, 100);
            this.recordedAt = Math.max(0L, recordedAt);
        }
        public String getName() { return name; }
        public boolean identifiedSuspect() { return identifiedSuspect; }
        public int getReliability() { return reliability; }
    }

    public static final class CaseRecord {
        private final int id;
        private final String dimension;
        private final int x, y, z;
        private final String crimeType;
        private final String victimName;
        private final UUID suspectId;
        private final String suspectName;
        private final long reportedAt;
        private final boolean identifiedWitness;
        private boolean bodyLocated;
        private boolean sceneExamined;
        private boolean closed;
        private String closeReason;
        private int officersDispatched;
        private final List<WitnessStatement> witnessStatements = new ArrayList<>();

        private CaseRecord(int id, String dimension, int x, int y, int z, String crimeType,
                           String victimName, UUID suspectId, String suspectName, long reportedAt,
                           boolean identifiedWitness, boolean bodyLocated, boolean sceneExamined,
                           boolean closed, String closeReason, int officersDispatched) {
            this.id=id; this.dimension=dimension; this.x=x; this.y=y; this.z=z;
            this.crimeType=crimeType; this.victimName=victimName == null ? "" : victimName;
            this.suspectId=suspectId; this.suspectName=suspectName == null ? "" : suspectName;
            this.reportedAt=reportedAt; this.identifiedWitness=identifiedWitness;
            this.bodyLocated=bodyLocated; this.sceneExamined=sceneExamined; this.closed=closed;
            this.closeReason=closeReason == null ? "" : closeReason; this.officersDispatched=officersDispatched;
        }
        public int getId() { return id; }
        public String getDimension() { return dimension; }
        public int getX() { return x; } public int getY() { return y; } public int getZ() { return z; }
        public String getCrimeType() { return crimeType; }
        public String getVictimName() { return victimName; }
        public String getSuspectName() { return suspectName; }
        public boolean hasKnownSuspect() { return suspectId != null; }
        public int getOfficersDispatched() { return officersDispatched; }
        public List<WitnessStatement> getWitnessStatements() {
            return Collections.unmodifiableList(new ArrayList<>(witnessStatements));
        }
        public int getWitnessCount() { return witnessStatements.size(); }
        public int getIdentifiedWitnessCount() {
            int count = 0;
            for (WitnessStatement witness : witnessStatements) if (witness.identifiedSuspect) count++;
            return count;
        }
        public int getAverageWitnessReliability() {
            if (witnessStatements.isEmpty()) return 0;
            int total = 0;
            for (WitnessStatement witness : witnessStatements) total += witness.reliability;
            return Math.round((float) total / witnessStatements.size());
        }
        private boolean addWitnessStatement(WitnessStatement statement) {
            for (int i = 0; i < witnessStatements.size(); i++) {
                WitnessStatement existing = witnessStatements.get(i);
                if (existing.uuid.equals(statement.uuid)) {
                    boolean identified = existing.identifiedSuspect || statement.identifiedSuspect;
                    int reliability = Math.max(existing.reliability, statement.reliability);
                    long recordedAt = Math.min(existing.recordedAt, statement.recordedAt);
                    boolean changed = identified != existing.identifiedSuspect
                            || reliability != existing.reliability || recordedAt != existing.recordedAt;
                    if (changed) {
                        witnessStatements.set(i, new WitnessStatement(existing.uuid, existing.name,
                                identified, reliability, recordedAt));
                    }
                    return changed;
                }
            }
            if (witnessStatements.size() >= MAX_WITNESSES_PER_CASE) return false;
            witnessStatements.add(statement);
            return true;
        }
        public boolean hasBodyEvidence() { return bodyLocated; }
        public boolean isSceneExamined() { return sceneExamined; }
        public int getEvidenceScore() {
            int score = 10;
            if (identifiedWitness) score += 25;
            if (bodyLocated) score += 30;
            if (sceneExamined) score += 25;
            if (closed) score += 10;
            score += Math.min(20, witnessStatements.size() * 5);
            return Math.min(100, score);
        }
        public String getStatusKey() {
            if (closed) return "case.huhumn.status.closed";
            if (sceneExamined) return "case.huhumn.status.evidence";
            if (officersDispatched > 0) return "case.huhumn.status.dispatched";
            return "case.huhumn.status.reported";
        }
    }
}
