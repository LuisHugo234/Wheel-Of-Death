package com.luishugomod01.oguh.bunker;

import com.luishugomod01.Ruleta_Hardcore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

public final class BunkerOguhSavedData extends SavedData {

    public record BlockSnapshot(BlockPos pos, BlockState state) {
        public static final Codec<BlockSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(BlockSnapshot::pos),
                BlockState.CODEC.fieldOf("state").forGetter(BlockSnapshot::state)
        ).apply(instance, BlockSnapshot::new));
    }

    public record BoxBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        public static final BoxBounds EMPTY = new BoxBounds(0, 0, 0, 0, 0, 0);
        public static final Codec<BoxBounds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("minX").forGetter(BoxBounds::minX),
                Codec.INT.fieldOf("minY").forGetter(BoxBounds::minY),
                Codec.INT.fieldOf("minZ").forGetter(BoxBounds::minZ),
                Codec.INT.fieldOf("maxX").forGetter(BoxBounds::maxX),
                Codec.INT.fieldOf("maxY").forGetter(BoxBounds::maxY),
                Codec.INT.fieldOf("maxZ").forGetter(BoxBounds::maxZ)
        ).apply(instance, BoxBounds::new));
    }

    public static final Codec<BunkerOguhSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("active", false).forGetter(BunkerOguhSavedData::isActive),
            BlockPos.CODEC.optionalFieldOf("origin", BlockPos.ZERO).forGetter(BunkerOguhSavedData::getOrigin),
            Direction.CODEC.optionalFieldOf("facing", Direction.SOUTH).forGetter(BunkerOguhSavedData::getFacing),
            BoxBounds.CODEC.optionalFieldOf("outerBounds", BoxBounds.EMPTY).forGetter(BunkerOguhSavedData::getOuterBounds),
            BoxBounds.CODEC.optionalFieldOf("interiorBounds", BoxBounds.EMPTY).forGetter(BunkerOguhSavedData::getInteriorBounds),
            Codec.LONG.optionalFieldOf("expireGameTime", 0L).forGetter(BunkerOguhSavedData::getExpireGameTime),
            Codec.BOOL.optionalFieldOf("puertaCerrada", false).forGetter(BunkerOguhSavedData::isPuertaCerrada),
            BlockSnapshot.CODEC.listOf().optionalFieldOf("snapshots", List.of()).forGetter(BunkerOguhSavedData::getSnapshots)
    ).apply(instance, BunkerOguhSavedData::new));

    public static final SavedDataType<BunkerOguhSavedData> TYPE = new SavedDataType<>(
            Ruleta_Hardcore.id("bunker_oguh"),
            BunkerOguhSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_FORCED_CHUNKS
    );

    private boolean active;
    private BlockPos origin;
    private Direction facing;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;
    private int interiorMinX;
    private int interiorMinY;
    private int interiorMinZ;
    private int interiorMaxX;
    private int interiorMaxY;
    private int interiorMaxZ;
    private long expireGameTime;
    private boolean puertaCerrada;
    private List<BlockSnapshot> snapshots;

    public BunkerOguhSavedData() {
        this.active = false;
        this.origin = BlockPos.ZERO;
        this.facing = Direction.SOUTH;
        this.snapshots = new ArrayList<>();
    }

    private BunkerOguhSavedData(
            boolean active,
            BlockPos origin,
            Direction facing,
            BoxBounds outerBounds,
            BoxBounds interiorBounds,
            long expireGameTime,
            boolean puertaCerrada,
            List<BlockSnapshot> snapshots
    ) {
        this.active = active;
        this.origin = origin != null ? origin : BlockPos.ZERO;
        this.facing = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.SOUTH;
        BoxBounds outer = outerBounds != null ? outerBounds : BoxBounds.EMPTY;
        BoxBounds inner = interiorBounds != null ? interiorBounds : BoxBounds.EMPTY;
        this.minX = outer.minX();
        this.minY = outer.minY();
        this.minZ = outer.minZ();
        this.maxX = outer.maxX();
        this.maxY = outer.maxY();
        this.maxZ = outer.maxZ();
        this.interiorMinX = inner.minX();
        this.interiorMinY = inner.minY();
        this.interiorMinZ = inner.minZ();
        this.interiorMaxX = inner.maxX();
        this.interiorMaxY = inner.maxY();
        this.interiorMaxZ = inner.maxZ();
        this.expireGameTime = expireGameTime;
        this.puertaCerrada = puertaCerrada;
        this.snapshots = new ArrayList<>(snapshots != null ? snapshots : List.of());
    }

    public BoxBounds getOuterBounds() {
        return new BoxBounds(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }

    public BoxBounds getInteriorBounds() {
        return new BoxBounds(
                this.interiorMinX, this.interiorMinY, this.interiorMinZ,
                this.interiorMaxX, this.interiorMaxY, this.interiorMaxZ
        );
    }

    public static BunkerOguhSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean isActive() {
        return this.active;
    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public Direction getFacing() {
        return this.facing;
    }

    public int getMinX() {
        return this.minX;
    }

    public int getMinY() {
        return this.minY;
    }

    public int getMinZ() {
        return this.minZ;
    }

    public int getMaxX() {
        return this.maxX;
    }

    public int getMaxY() {
        return this.maxY;
    }

    public int getMaxZ() {
        return this.maxZ;
    }

    public int getInteriorMinX() {
        return this.interiorMinX;
    }

    public int getInteriorMinY() {
        return this.interiorMinY;
    }

    public int getInteriorMinZ() {
        return this.interiorMinZ;
    }

    public int getInteriorMaxX() {
        return this.interiorMaxX;
    }

    public int getInteriorMaxY() {
        return this.interiorMaxY;
    }

    public int getInteriorMaxZ() {
        return this.interiorMaxZ;
    }

    public long getExpireGameTime() {
        return this.expireGameTime;
    }

    public boolean isPuertaCerrada() {
        return this.puertaCerrada;
    }

    public List<BlockSnapshot> getSnapshots() {
        return this.snapshots;
    }

    public void setBunker(
            BlockPos origin,
            Direction facing,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            int interiorMinX,
            int interiorMinY,
            int interiorMinZ,
            int interiorMaxX,
            int interiorMaxY,
            int interiorMaxZ,
            long expireGameTime,
            boolean puertaCerrada,
            List<BlockSnapshot> snapshots
    ) {
        this.active = true;
        this.origin = origin.immutable();
        this.facing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
        this.interiorMinX = interiorMinX;
        this.interiorMinY = interiorMinY;
        this.interiorMinZ = interiorMinZ;
        this.interiorMaxX = interiorMaxX;
        this.interiorMaxY = interiorMaxY;
        this.interiorMaxZ = interiorMaxZ;
        this.expireGameTime = expireGameTime;
        this.puertaCerrada = puertaCerrada;
        this.snapshots = new ArrayList<>(snapshots);
        this.setDirty();
    }

    public void setPuertaCerrada(boolean puertaCerrada) {
        if (this.puertaCerrada != puertaCerrada) {
            this.puertaCerrada = puertaCerrada;
            this.setDirty();
        }
    }

    public void setExpireGameTime(long expireGameTime) {
        this.expireGameTime = expireGameTime;
        this.setDirty();
    }

    public void clear() {
        this.active = false;
        this.origin = BlockPos.ZERO;
        this.facing = Direction.SOUTH;
        this.minX = 0;
        this.minY = 0;
        this.minZ = 0;
        this.maxX = 0;
        this.maxY = 0;
        this.maxZ = 0;
        this.interiorMinX = 0;
        this.interiorMinY = 0;
        this.interiorMinZ = 0;
        this.interiorMaxX = 0;
        this.interiorMaxY = 0;
        this.interiorMaxZ = 0;
        this.expireGameTime = 0L;
        this.puertaCerrada = false;
        this.snapshots.clear();
        this.setDirty();
    }

    public boolean containsOuter(int x, int y, int z) {
        return this.active
                && x >= this.minX && x <= this.maxX
                && y >= this.minY && y <= this.maxY
                && z >= this.minZ && z <= this.maxZ;
    }

    public boolean containsOuter(double x, double y, double z, double margin) {
        return this.active
                && x >= (this.minX - margin) && x <= (this.maxX + 1.0 + margin)
                && y >= (this.minY - margin) && y <= (this.maxY + 1.0 + margin)
                && z >= (this.minZ - margin) && z <= (this.maxZ + 1.0 + margin);
    }

    public boolean containsInterior(double x, double y, double z) {
        return this.active
                && x >= this.interiorMinX && x <= (this.interiorMaxX + 1.0)
                && y >= this.interiorMinY && y <= (this.interiorMaxY + 1.0)
                && z >= this.interiorMinZ && z <= (this.interiorMaxZ + 1.0);
    }
}
