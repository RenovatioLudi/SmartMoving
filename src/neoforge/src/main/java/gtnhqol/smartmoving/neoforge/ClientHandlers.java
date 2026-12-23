package gtnhqol.smartmoving.neoforge;

import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.client.ClientHooks;

/** Keeps the client classes out of the registration code a dedicated server runs. */
final class ClientHandlers {

    private ClientHandlers() {
    }

    static void packet(Packets.ToClient payload) {
        ClientHooks.onPacket(payload.data());
    }
}
