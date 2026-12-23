package gtnhqol.smartmoving;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.smart.moving.config.SmartMovingConfig;

/** What the common code needs from the loader. The entry points set these before the game starts. */
public final class Platform {

    public static final String MODID = "smartmoving";

    /** Client: sends one Smart Moving packet to the server, if the server has the mod. */
    public static Consumer<byte[]> toServer = data -> {
    };
    /** Server: sends one packet to a player, if their client has the mod. */
    public static BiConsumer<ServerPlayer, byte[]> toPlayer = (player, data) -> {
    };
    /** Server: sends one packet to everyone who sees this player. */
    public static BiConsumer<ServerPlayer, byte[]> toTracking = (player, data) -> {
    };
    /** The loader's living jump event, which other mods listen to. */
    public static Consumer<LivingEntity> livingJump = entity -> {
    };
    /** Client: the options a single player or LAN game runs its server half with. */
    public static Supplier<SmartMovingConfig> integratedServerConfig;
    /** Client: whether the running server is this game's own. */
    public static BooleanSupplier isLocalServer = () -> false;

    public static Path configRoot = Path.of(".");

    private Platform() {
    }

    /** The game folder (the source keeps its two option files there). */
    public static Path gameDir() {
        return configRoot;
    }

    public static void sendToServer(byte[] data) {
        toServer.accept(data);
    }

    public static void onLivingJump(LivingEntity entity) {
        livingJump.accept(entity);
    }
}
