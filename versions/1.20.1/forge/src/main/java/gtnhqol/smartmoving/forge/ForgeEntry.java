package gtnhqol.smartmoving.forge;

import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.server.ServerHooks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * The Forge 1.20.1 entry point on both sides. The packets are optional: a client or a server without the mod can still
 * connect.
 */
@Mod(Platform.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));
        Platform.configRoot = FMLPaths.GAMEDIR.get();
        Platform.livingJump = ForgeHooks::onLivingJump;
        ForgeNet.register();
        MinecraftForge.EVENT_BUS.addListener((ServerStartingEvent e) -> ServerHooks.onServerStarting(e.getServer()));

        // the client half is a class of its own so a dedicated server never loads it
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
    }

}
