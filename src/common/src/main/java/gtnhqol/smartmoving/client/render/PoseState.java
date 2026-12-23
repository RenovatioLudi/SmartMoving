package gtnhqol.smartmoving.client.render;

/** From 26.1.2: what a player's render state carries for Smart Moving, added by a mixin. */
public interface PoseState {

    SmartPose smartmoving$pose();

    void smartmoving$setPose(SmartPose pose);

    boolean smartmoving$isSmall();

    void smartmoving$setSmall(boolean small);
}
