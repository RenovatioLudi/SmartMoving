package net.smart.moving;

import gtnhqol.smartmoving.compat.EntityPlayer;

/**
 * When Smart Moving steps aside. The source did so for other mods' gravity, ships, elytra and spectators; vanilla has
 * elytra gliding, spectators and the riptide spin of its own now.
 */
public class Compat {

	public static boolean isBlockedByIncompatibility(EntityPlayer sp)
	{
		return sp.entity.isSpectator() || sp.entity.isFallFlying() || sp.entity.isAutoSpinAttack() || sp.entity.isSleeping();
	}
}
