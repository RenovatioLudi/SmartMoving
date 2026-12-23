// ==================================================================
// This file is part of Smart Moving.
//
// Smart Moving is free software: you can redistribute it and/or
// modify it under the terms of the GNU General Public License as
// published by the Free Software Foundation, either version 3 of the
// License, or (at your option) any later version.
//
// Smart Moving is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with Smart Moving. If not, see <http://www.gnu.org/licenses/>.
// ==================================================================

package net.smart.moving;

import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.compat.*;

import net.smart.moving.config.*;
import net.smart.properties.*;

public class SmartMovingComm extends SmartMovingContext implements IPacketReceiver, IPacketSender
{
	@Override
	public boolean processStatePacket(byte[] packet, IEntityPlayerMP player, int entityId, long state)
	{
		SmartMovingOther moving = (SmartMovingOther)SmartMovingFactory.getOtherSmartMoving(entityId);
		if(moving != null)
			moving.processStatePacket(state);
		return true;
	}

	@Override
	public boolean processConfigInfoPacket(byte[] packet, IEntityPlayerMP player, String info)
	{
		return false;
	}

	@Override
	public boolean processConfigContentPacket(byte[] packet, IEntityPlayerMP player, String[] content, String username)
	{
		processConfigPacket(content, username, false);
		return true;
	}

	@Override
	public boolean processConfigChangePacket(byte[] packet, IEntityPlayerMP player)
	{
		SmartMovingOptions.writeNoRightsToChangeConfigMessageToChat(isConnectedToRemoteServer());
		return true;
	}

	@Override
	public boolean processSpeedChangePacket(byte[] packet, IEntityPlayerMP player, int difference, String username)
	{
		if(difference == 0)
			SmartMovingOptions.writeNoRightsToChangeSpeedMessageToChat(isConnectedToRemoteServer());
		else
		{
			Config.changeSpeed(difference);
			Options.writeServerSpeedMessageToChat(username, Config._globalConfig.value);
		}
		return true;
	}

	@Override
	public boolean processHungerChangePacket(byte[] packet, IEntityPlayerMP player, float hunger)
	{
		return false;
	}

	@Override
	public boolean processSoundPacket(byte[] packet, IEntityPlayerMP player, String soundId, float distance, float pitch)
	{
		return false;
	}

	private static boolean isConnectedToRemoteServer()
	{
		return !Minecraft.getMinecraft().isLocalServer();
	}

	public static void processConfigPacket(String[] content, String username, boolean blockCode)
	{
		boolean isGloballyConfigured = false;
		if(content != null && content.length == 2 && Options._globalConfig.getCurrentKey().equals(content[0]))
		{
			isGloballyConfigured = "true".equals(content[1]);
			content = null;
		}

		boolean wasEnabled = Config.enabled;
		boolean first = Config != ServerConfig;
		if(first)
			ServerConfig.reset();

		if(content != null)
			if(content.length != 0)
			{
				ServerConfig.loadFromProperties(content, blockCode);
				isGloballyConfigured = ServerConfig._globalConfig.value;
			}
			else
			{
				Config = Options;
				Options.writeServerDeconfigMessageToChat();
				return;
			}
		else
		{
			ServerConfig.load(false);
			ServerConfig.setCurrentKey(null);
		}

		ServerConfig._globalConfig.value = isGloballyConfigured;

		if(!first)
		{
			Options.writeServerReconfigMessageToChat(wasEnabled, username, isGloballyConfigured);
			return;
		}

		Config = ServerConfig;
		Options.writeServerConfigMessageToChat();
		if (!blockCode)
			SmartMovingPacketStream.sendConfigInfo(SmartMovingComm.instance, SmartMovingConfig._sm_current);
	}

	@Override
	public void sendPacket(byte[] data)
	{
		Platform.sendToServer(data);
	}

	/** Server messages starting with \u00a70\u00a71 and ending with \u00a7f\u00a7f switch features off. */
	public static boolean processBlockCode(String text)
	{
		if(!text.startsWith("\u00a70\u00a71") || !text.endsWith("\u00a7f\u00a7f"))
			return false;

		String codes = text.substring(4, text.length() - 4);
		processBlockCode(codes, "\u00a70", Options._baseClimb, "standard");
		processBlockCode(codes, "\u00a71", Options._freeClimb);
		processBlockCode(codes, "\u00a72", Options._ceilingClimbing);
		processBlockCode(codes, "\u00a73", Options._swim);
		processBlockCode(codes, "\u00a74", Options._dive);
		processBlockCode(codes, "\u00a75", Options._crawl);
		processBlockCode(codes, "\u00a76", Options._slide);
		processBlockCode(codes, "\u00a77", Options._fly);
		processBlockCode(codes, "\u00a78", Options._jumpCharge);
		processBlockCode(codes, "\u00a79", Options._headJump);
		processBlockCode(codes, "\u00a7a", Options._angleJumpSide);
		processBlockCode(codes, "\u00a7b", Options._angleJumpBack);
		return true;
	}

	private static void processBlockCode(String text, String blockCode, Property<?> property, String... value)
	{
		if(text.contains(blockCode))
			processConfigPacket(new String[] { property.getCurrentKey(), value.length > 0 ? value[0] : "false" }, null, true);
	}

	public static final SmartMovingComm instance = new SmartMovingComm();
}