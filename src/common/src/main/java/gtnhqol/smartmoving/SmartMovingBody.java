package gtnhqol.smartmoving;

/**
 * Implemented on every player by a mixin: whether Smart Moving has them small (crawling, sliding, swimming, diving,
 * head jumping), which gives them the 0.6 by 0.8 box with the eye at 0.62.
 */
public interface SmartMovingBody {

    boolean smartmoving$isSmall();

    void smartmoving$setSmall(boolean small);
}
