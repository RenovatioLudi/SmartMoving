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

import java.io.*;
import java.util.*;


public class SmartMovingPacketStream
{
	public static final Set<StackTraceElement> errors = new HashSet<StackTraceElement>();

	public static void receivePacket(byte[] packet, IPacketReceiver comm, IEntityPlayerMP player)
	{
		try
		{
			ByteArrayInputStream byteInput = new ByteArrayInputStream(packet);
			DataInputStream objectInput = new DataInputStream(byteInput);
			byte packetId = objectInput.readByte();
			switch(packetId)
			{
				case SmartMovingInfo.StatePacketId:
					int entityId = objectInput.readInt();
					long state = objectInput.readLong();
					comm.processStatePacket(packet, player, entityId, state);
					break;
				case SmartMovingInfo.ConfigInfoPacketId:
					String info = readString(objectInput);
					comm.processConfigInfoPacket(packet, player, info);
					break;
				case SmartMovingInfo.ConfigContentPacketId:
					String[] content = readStrings(objectInput);
					String username = readString(objectInput);
					comm.processConfigContentPacket(packet, player, content, username);
					break;
				case SmartMovingInfo.ConfigChangePacketId:
					comm.processConfigChangePacket(packet, player);
					break;
				case SmartMovingInfo.SpeedChangePacketId:
					int difference = objectInput.readInt();
					username = readString(objectInput);
					comm.processSpeedChangePacket(packet, player, difference, username);
					break;
				case SmartMovingInfo.HungerChangePacketId:
					float hunger = objectInput.readFloat();
					comm.processHungerChangePacket(packet, player, hunger);
					break;
				case SmartMovingInfo.SoundPacketId:
					String soundId = readString(objectInput);
					float volume = objectInput.readFloat();
					float pitch = objectInput.readFloat();
					comm.processSoundPacket(packet, player, soundId, volume, pitch);
					break;
				default:
					throw new RuntimeException("Unknown packet id '" + packetId + "' found");
			}
		}
		catch(Throwable t)
		{
			if(errors.add(t.getStackTrace()[0]))
				t.printStackTrace();
			else
				System.err.println(t.getClass().getName() + ": " + t.getMessage());
		}
	}

	public static void sendState(IPacketSender comm, int entityId, long state)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.StatePacketId);
			objectOutput.writeInt(entityId);
			objectOutput.writeLong(state);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendConfigInfo(IPacketSender comm, String info)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.ConfigInfoPacketId);
			writeString(objectOutput, info);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendConfigContent(IPacketSender comm, String[] content, String username)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.ConfigContentPacketId);
			writeStrings(objectOutput, content);
			writeString(objectOutput, username);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendConfigChange(IPacketSender comm)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.ConfigChangePacketId);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendSpeedChange(IPacketSender comm, int difference, String username)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.SpeedChangePacketId);
			objectOutput.writeInt(difference);
			writeString(objectOutput, username);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendHungerChange(IPacketSender comm, float hunger)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.HungerChangePacketId);
			objectOutput.writeFloat(hunger);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	public static void sendSound(IPacketSender comm, String soundId, float volume, float pitch)
	{
		ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
		try
		{
			DataOutputStream objectOutput = new DataOutputStream(byteOutput);
			objectOutput.writeByte(SmartMovingInfo.SoundPacketId);
			writeString(objectOutput, soundId);
			objectOutput.writeFloat(volume);
			objectOutput.writeFloat(pitch);
			objectOutput.flush();
		}
		catch(Throwable t)
		{
			throw new RuntimeException(t);
		}
		comm.sendPacket(byteOutput.toByteArray());
	}

	// Strings as a presence flag and UTF, arrays with their length: the source sent Java serialization, which is
	// unsafe to read from the network.
	private static void writeString(DataOutputStream output, String value) throws IOException
	{
		output.writeBoolean(value != null);
		if(value != null)
			output.writeUTF(value);
	}

	private static String readString(DataInputStream input) throws IOException
	{
		return input.readBoolean() ? input.readUTF() : null;
	}

	private static void writeStrings(DataOutputStream output, String[] values) throws IOException
	{
		output.writeInt(values == null ? -1 : values.length);
		if(values != null)
			for(int i = 0; i < values.length; i++)
				writeString(output, values[i]);
	}

	private static String[] readStrings(DataInputStream input) throws IOException
	{
		int length = input.readInt();
		if(length < 0)
			return null;
		if(length > 4096)
			throw new IOException("too many entries: " + length);
		String[] values = new String[length];
		for(int i = 0; i < length; i++)
			values[i] = readString(input);
		return values;
	}
}
