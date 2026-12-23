package gtnhqol.smartmoving.server;

import java.util.List;

import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.SmartMovingBody;
import gtnhqol.smartmoving.compat.AxisAlignedBB;
import gtnhqol.smartmoving.compat.World;
import gtnhqol.smartmoving.mixin.ServerGamePacketListenerAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.smart.moving.IEntityPlayerMP;
import net.smart.moving.SmartMovingServer;

/** A server player as the source's server half sees one ({@link IEntityPlayerMP}). */
public final class ServerPlayerFacade implements IEntityPlayerMP {

    public final ServerPlayer player;
    public final SmartMovingServer moving;
    /** Set while the game adds movement exhaustion that the source replaces with the client's value. */
    private boolean passExhaustion;

    public ServerPlayerFacade(ServerPlayer player) {
        this.player = player;
        this.moving = new SmartMovingServer(this, false);
    }

    public static ServerPlayerFacade of(ServerPlayer player) {
        return ((SmartMovingServerPlayer) player).smartmoving$facade();
    }

    /** Whether an exhaustion call comes from this class and has to go through. */
    public boolean passesExhaustion() {
        return passExhaustion;
    }

    @Override
    public void sendPacket(byte[] data) {
        Platform.toPlayer.accept(player, data);
    }

    @Override
    public void sendPacketToTrackedPlayers(byte[] packet) {
        // everyone who has the player's chunk loaded; a client that does not see the player ignores the packet
        ServerLevel level = (ServerLevel) player.level();
        for (ServerPlayer other : level.getChunkSource().chunkMap.getPlayers(player.chunkPosition(), false)) {
            if (other != player) Platform.toPlayer.accept(other, packet);
        }
    }

    @Override
    public int getEntityId() {
        return player.getId();
    }

    @Override
    public String getUsername() {
        return player.getScoreboardName();
    }

    @Override
    public void resetFallDistance() {
        player.fallDistance = 0;
        player.setDeltaMovement(player.getDeltaMovement().x, 0.08, player.getDeltaMovement().z);
    }

    @Override
    public void resetTicksForFloatKick() {
        ((ServerGamePacketListenerAccessor) player.connection).smartmoving$setAboveGroundTickCount(0);
    }

    @Override
    public void setHeight(float height) {
        ((SmartMovingBody) player).smartmoving$setSmall(height < 1.0F);
    }

    @Override
    public boolean localIsEntityInsideOpaqueBlock() {
        return player.isInWall();
    }

    @Override
    public SmartMovingServer getMoving() {
        return moving;
    }

    @Override
    public IEntityPlayerMP[] getAllPlayers() {
        //#if >=26.1.2
        List<ServerPlayer> players = player.level().getServer().getPlayerList().getPlayers();
        //#else
        List<ServerPlayer> players = player.server.getPlayerList().getPlayers();
        //#endif
        IEntityPlayerMP[] result = new IEntityPlayerMP[players.size()];
        for (int i = 0; i < result.length; i++) result[i] = of(players.get(i));
        return result;
    }

    @Override
    public float doGetHealth() {
        return player.getHealth();
    }

    @Override
    public AxisAlignedBB getBox() {
        return AxisAlignedBB.of(player.getBoundingBox());
    }

    @Override
    public AxisAlignedBB expandBox(AxisAlignedBB box, double x, double y, double z) {
        return box.expand(x, y, z);
    }

    @Override
    public List<?> getEntitiesExcludingPlayer(AxisAlignedBB box) {
        return player.level().getEntities(player, box.toAABB());
    }

    @Override
    public boolean isDeadEntity(Entity entity) {
        return entity.isRemoved();
    }

    @Override
    public void onCollideWithPlayer(Entity entity) {
        if (!player.isSpectator()) entity.playerTouch(player);
    }

    @Override
    public void localAddExhaustion(float exhaustion) {
        passExhaustion = true;
        try {
            player.causeFoodExhaustion(exhaustion);
        } finally {
            passExhaustion = false;
        }
    }

    @Override
    public void localPlaySound(String soundId, float volume, float pitch) {
        SoundEvent sound = World.sound(soundId);
        // heard by everyone else; the player's own client has played it already
        if (sound != null) player.playSound(sound, volume, pitch);
    }
}
