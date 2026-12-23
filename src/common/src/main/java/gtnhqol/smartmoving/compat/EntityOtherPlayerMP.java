package gtnhqol.smartmoving.compat;

import net.minecraft.client.player.RemotePlayer;

/** Another player on the client. */
public final class EntityOtherPlayerMP extends EntityPlayer {

    public EntityOtherPlayerMP(RemotePlayer entity) {
        super(entity);
    }
}
