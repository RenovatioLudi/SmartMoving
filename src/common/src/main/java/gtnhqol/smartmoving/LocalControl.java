package gtnhqol.smartmoving;

import net.minecraft.world.phys.Vec3;

/**
 * Implemented on the local player by a client mixin, so that the mixins on classes both sides share can ask Smart
 * Moving without naming client classes. Each question answers "no" while Smart Moving is off or stepping aside.
 */
public interface LocalControl {

    boolean smartmoving$isActive();

    /** The source's moveEntityWithHeading in place of the game's travel. */
    void smartmoving$travel(Vec3 input);

    /** After every travel: the movement statistics the source took after moveEntityWithHeading. */
    void smartmoving$moved();

    /** The source handles jumps itself: true if the game's jump is not to happen. */
    boolean smartmoving$jump();

    boolean smartmoving$isSneaking();

    boolean smartmoving$isSwimming();

    boolean smartmoving$isClimbingLadderOrVine();

    /** In a block the source never knew how to climb (scaffolding, cave vines, powder snow): the game handles it. */
    boolean smartmoving$vanillaClimbing();

    /** No step sounds while sliding, crawling, climbing or diving. */
    boolean smartmoving$mutesSteps();
}
