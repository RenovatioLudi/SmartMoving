package gtnhqol.smartmoving.compat;

import net.minecraft.world.phys.AABB;

/** A mutable bounding box, as in 1.7.10. */
public final class AxisAlignedBB {

    public double minX, minY, minZ, maxX, maxY, maxZ;

    private AxisAlignedBB(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    public static AxisAlignedBB getBoundingBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AxisAlignedBB of(AABB box) {
        return new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public AABB toAABB() {
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public void setBB(AxisAlignedBB other) {
        minX = other.minX;
        minY = other.minY;
        minZ = other.minZ;
        maxX = other.maxX;
        maxY = other.maxY;
        maxZ = other.maxZ;
    }

    public AxisAlignedBB copy() {
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public AxisAlignedBB expand(double x, double y, double z) {
        return new AxisAlignedBB(minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z);
    }

    public AxisAlignedBB contract(double x, double y, double z) {
        return new AxisAlignedBB(minX + x, minY + y, minZ + z, maxX - x, maxY - y, maxZ - z);
    }

    public AxisAlignedBB offset(double x, double y, double z) {
        minX += x;
        minY += y;
        minZ += z;
        maxX += x;
        maxY += y;
        maxZ += z;
        return this;
    }

    public AxisAlignedBB getOffsetBoundingBox(double x, double y, double z) {
        return copy().offset(x, y, z);
    }

    /** Stretches the box towards the given direction, as the 1.7.10 addCoord. */
    public AxisAlignedBB addCoord(double x, double y, double z) {
        AxisAlignedBB box = copy();
        if (x < 0) box.minX += x; else box.maxX += x;
        if (y < 0) box.minY += y; else box.maxY += y;
        if (z < 0) box.minZ += z; else box.maxZ += z;
        return box;
    }

    public double calculateXOffset(AxisAlignedBB other, double offset) {
        if (other.maxY <= minY || other.minY >= maxY || other.maxZ <= minZ || other.minZ >= maxZ) return offset;
        if (offset > 0 && other.maxX <= minX) return Math.min(offset, minX - other.maxX);
        if (offset < 0 && other.minX >= maxX) return Math.max(offset, maxX - other.minX);
        return offset;
    }

    public double calculateYOffset(AxisAlignedBB other, double offset) {
        if (other.maxX <= minX || other.minX >= maxX || other.maxZ <= minZ || other.minZ >= maxZ) return offset;
        if (offset > 0 && other.maxY <= minY) return Math.min(offset, minY - other.maxY);
        if (offset < 0 && other.minY >= maxY) return Math.max(offset, maxY - other.minY);
        return offset;
    }

    public double calculateZOffset(AxisAlignedBB other, double offset) {
        if (other.maxX <= minX || other.minX >= maxX || other.maxY <= minY || other.minY >= maxY) return offset;
        if (offset > 0 && other.maxZ <= minZ) return Math.min(offset, minZ - other.maxZ);
        if (offset < 0 && other.minZ >= maxZ) return Math.max(offset, maxZ - other.minZ);
        return offset;
    }
}
