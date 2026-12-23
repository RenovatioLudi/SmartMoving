package gtnhqol.smartmoving.compat;

/** The part of the 1.7.10 block materials the ported sources look at. */
public final class Material {

    public static final Material air = new Material(false);
    public static final Material rock = new Material(true);
    public static final Material plants = new Material(false);
    public static final Material water = new Material(false);
    public static final Material lava = new Material(false);

    private final boolean solid;

    private Material(boolean solid) {
        this.solid = solid;
    }

    /** 1.7.10's blocksMovement: true for every material here that is solid. */
    public boolean blocksMovement() {
        return isSolid();
    }

    public boolean isSolid() {
        return solid;
    }
}
