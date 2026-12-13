/*
 * Copyright (c) 2026, AJD
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.retronpcswapper.cache;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dev-only: the int constants of a gameval class such as {@code ObjectID}, read from its class file
 * on the classpath, so a generator can write {@code ObjectID.NAME} rather than a bare id. Reads the
 * constant pool and each field's ConstantValue attribute directly; no reflection.
 */
final class GamevalNames
{
	private GamevalNames()
	{
	}

	/** Every {@code static final int} constant of the class, by value. The first name read wins a tie. */
	static Map<Integer, String> namesByValue(Class<?> type) throws IOException
	{
		Map<Integer, String> names = new HashMap<>();
		for (Map.Entry<String, Integer> constant : valuesByName(type).entrySet())
		{
			names.putIfAbsent(constant.getValue(), constant.getKey());
		}
		return names;
	}

	/** Every {@code static final int} constant of the class, by name. */
	static Map<String, Integer> valuesByName(Class<?> type) throws IOException
	{
		String resource = type.getSimpleName() + ".class";
		try (InputStream raw = type.getResourceAsStream(resource))
		{
			if (raw == null)
			{
				throw new IOException("No class file for " + type.getName());
			}
			return read(new DataInputStream(raw));
		}
	}

	private static Map<String, Integer> read(DataInputStream in) throws IOException
	{
		in.readInt(); // magic
		in.readUnsignedShort();
		in.readUnsignedShort();
		int poolCount = in.readUnsignedShort();
		String[] utf8 = new String[poolCount];
		Integer[] ints = new Integer[poolCount];
		for (int i = 1; i < poolCount; i++)
		{
			int tag = in.readUnsignedByte();
			switch (tag)
			{
				case 1:
					utf8[i] = in.readUTF();
					break;
				case 3:
					ints[i] = in.readInt();
					break;
				case 4:
					in.readInt();
					break;
				case 5:
				case 6:
					in.readLong();
					i++;
					break;
				case 7:
				case 8:
				case 16:
				case 19:
				case 20:
					in.readUnsignedShort();
					break;
				case 9:
				case 10:
				case 11:
				case 12:
				case 17:
				case 18:
					in.readUnsignedShort();
					in.readUnsignedShort();
					break;
				case 15:
					in.readUnsignedByte();
					in.readUnsignedShort();
					break;
				default:
					throw new IOException("Unknown constant pool tag " + tag);
			}
		}

		in.readUnsignedShort(); // access
		in.readUnsignedShort(); // this
		in.readUnsignedShort(); // super
		int interfaces = in.readUnsignedShort();
		for (int i = 0; i < interfaces; i++)
		{
			in.readUnsignedShort();
		}

		Map<String, Integer> constants = new TreeMap<>();
		int fields = in.readUnsignedShort();
		for (int f = 0; f < fields; f++)
		{
			in.readUnsignedShort();
			String name = utf8[in.readUnsignedShort()];
			String descriptor = utf8[in.readUnsignedShort()];
			int attributes = in.readUnsignedShort();
			for (int a = 0; a < attributes; a++)
			{
				String attribute = utf8[in.readUnsignedShort()];
				int length = in.readInt();
				if ("ConstantValue".equals(attribute) && "I".equals(descriptor))
				{
					Integer value = ints[in.readUnsignedShort()];
					if (value != null)
					{
						constants.put(name, value);
					}
				}
				else
				{
					in.skipBytes(length);
				}
			}
		}
		return constants;
	}
}
