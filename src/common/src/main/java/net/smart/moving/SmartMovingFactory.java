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

import java.util.*;

import gtnhqol.smartmoving.compat.*;


public class SmartMovingFactory extends SmartMovingContext
{
	private static SmartMovingFactory factory;

	private Hashtable<Integer, SmartMovingOther> otherSmartMovings;

	public SmartMovingFactory()
	{
		if(factory != null)
			throw new RuntimeException("FATAL: Can only create one instance of type 'SmartMovingFactory'");
		factory = this;
	}

	protected static boolean isInitialized()
	{
		return factory != null;
	}

	public static void initialize()
	{
		if(!isInitialized())
			new SmartMovingFactory();
	}

	public static void handleMultiPlayerTick(Minecraft minecraft)
	{
		factory.doHandleMultiPlayerTick(minecraft);
	}

	public static SmartMoving getInstance(EntityPlayer entityPlayer)
	{
		return factory.doGetInstance(entityPlayer);
	}

	public static SmartMoving getOtherSmartMoving(int entityId)
	{
		return factory.doGetOtherSmartMoving(entityId);
	}

	public static SmartMovingOther getOtherSmartMoving(EntityOtherPlayerMP entity)
	{
		return factory.doGetOtherSmartMoving(entity);
	}

	protected void doHandleMultiPlayerTick(Minecraft minecraft)
	{
		for(net.minecraft.world.entity.player.Player player : minecraft.theWorld.level.players())
		{
			if(player instanceof net.minecraft.client.player.RemotePlayer)
			{
				SmartMovingOther moving = (SmartMovingOther)doGetOtherSmartMoving(player.getId());
				if(moving == null)
					continue;
				moving.sp.load();
				moving.sp.statistics.calculateAllStats();
				moving.spawnParticles(minecraft, player.getX() - player.xo, player.getZ() - player.zo);
				moving.foundAlive = true;
			}
		}

		if(otherSmartMovings == null || otherSmartMovings.isEmpty())
			return;

		Iterator<Integer> entityIds = otherSmartMovings.keySet().iterator();
		while(entityIds.hasNext())
		{
			Integer entityId = entityIds.next();
			SmartMovingOther moving = otherSmartMovings.get(entityId);
			if(moving.foundAlive)
				moving.foundAlive = false;
			else
				entityIds.remove();
		}
	}

	protected SmartMoving doGetInstance(EntityPlayer entityPlayer)
	{
		if(entityPlayer instanceof EntityOtherPlayerMP)
			return doGetOtherSmartMoving(entityPlayer.getEntityId());
		else if(entityPlayer instanceof EntityPlayerSP)
			return ((EntityPlayerSP)entityPlayer).getMoving();
		return null;
	}

	/** The state of another player, made on first use; null for anything else. */
	protected SmartMoving doGetOtherSmartMoving(int entityId)
	{
		SmartMovingOther moving = tryGetOtherSmartMoving(entityId);
		EntityPlayer player = Minecraft.getMinecraft().getPlayer(entityId);
		if(!(player instanceof EntityOtherPlayerMP))
			return moving;
		// the entity is new after a dimension change or a respawn
		if(moving == null || moving.sp.entity != player.entity)
			moving = addOtherSmartMoving((EntityOtherPlayerMP)player);
		return moving;
	}

	protected SmartMovingOther doGetOtherSmartMoving(EntityOtherPlayerMP entity)
	{
		return (SmartMovingOther)doGetOtherSmartMoving(entity.getEntityId());
	}

	protected final SmartMovingOther tryGetOtherSmartMoving(int entityId)
	{
		if(otherSmartMovings == null)
			otherSmartMovings = new Hashtable<Integer, SmartMovingOther>();
		return otherSmartMovings.get(entityId);
	}

	protected final SmartMovingOther addOtherSmartMoving(EntityOtherPlayerMP entity)
	{
		SmartMovingOther moving = new SmartMovingOther(entity);
		otherSmartMovings.put(entity.getEntityId(), moving);
		return moving;
	}
}
