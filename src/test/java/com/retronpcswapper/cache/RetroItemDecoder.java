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

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * Dev-only: decodes the item definitions of a 2005 cache, obj.dat and obj.idx in config.jag, in the
 * 2005 client's opcode set. Only what the item generator compares is kept.
 */
final class RetroItemDecoder
{
	private RetroItemDecoder()
	{
	}

	/** One 2005 item definition. */
	@Data
	static final class Item
	{
		private int id;
		private String name;
		private int inventoryModel = -1;
		private int zoom2d = 2000;
		private int xan2d;
		private int yan2d;
		private int zan2d;
		private int xOffset2d;
		private int yOffset2d;
		private short[] colorFind = new short[0];
		private short[] colorReplace = new short[0];
		private int maleWear = -1;
		private int femaleWear = -1;
		private int certTemplate = -1;
		private int[] stackIds;
	}

	static Map<Integer, Item> decode(File cacheDir) throws IOException
	{
		RetroCacheReader reader = new RetroCacheReader(cacheDir);
		if (!reader.init())
		{
			throw new IOException("Could not read the cache at " + cacheDir.getAbsolutePath());
		}
		try
		{
			Map<String, byte[]> files = reader.readArchive(reader.readFile(0, 2));
			byte[] dat = files.get(String.valueOf(RetroCacheReader.hashFileName("obj.dat")));
			byte[] idx = files.get(String.valueOf(RetroCacheReader.hashFileName("obj.idx")));
			if (dat == null || idx == null)
			{
				throw new IOException("config.jag has no obj.dat/obj.idx");
			}

			Map<Integer, Item> items = new HashMap<>();
			Buffer index = new Buffer(idx);
			int total = index.readUnsignedShort();
			int offset = 2;
			for (int id = 0; id < total; id++)
			{
				int length = index.readUnsignedShort();
				Buffer data = new Buffer(dat);
				data.setOffset(offset);
				Item item = decodeItem(id, data);
				if (item != null)
				{
					items.put(id, item);
				}
				offset += length;
			}
			return items;
		}
		finally
		{
			reader.close();
		}
	}

	private static Item decodeItem(int id, Buffer in)
	{
		Item item = new Item();
		item.setId(id);
		try
		{
			while (true)
			{
				int opcode = in.readUnsignedByte();
				switch (opcode)
				{
					case 0:
						return item;
					case 1:
						item.setInventoryModel(in.readUnsignedShort());
						break;
					case 2:
						item.setName(in.readString());
						break;
					case 3:
						in.readString();
						break;
					case 4:
						item.setZoom2d(in.readUnsignedShort());
						break;
					case 5:
						item.setXan2d(in.readUnsignedShort());
						break;
					case 6:
						item.setYan2d(in.readUnsignedShort());
						break;
					case 7:
						item.setXOffset2d((short) in.readUnsignedShort());
						break;
					case 8:
						item.setYOffset2d((short) in.readUnsignedShort());
						break;
					case 10:
						in.readUnsignedShort();
						break;
					case 11:
					case 16:
						break;
					case 12:
						in.readInt();
						break;
					case 23:
						item.setMaleWear(in.readUnsignedShort());
						in.readByte();
						break;
					case 24:
					case 26:
					case 78:
					case 79:
					case 90:
					case 91:
					case 92:
					case 93:
					case 97:
					case 110:
					case 111:
					case 112:
						in.readUnsignedShort();
						break;
					case 25:
						item.setFemaleWear(in.readUnsignedShort());
						in.readByte();
						break;
					case 95:
						item.setZan2d(in.readUnsignedShort());
						break;
					case 98:
						item.setCertTemplate(in.readUnsignedShort());
						break;
					case 113:
					case 114:
						in.readByte();
						break;
					case 115:
						in.readUnsignedByte();
						break;
					case 40:
					{
						int count = in.readUnsignedByte();
						short[] find = new short[count];
						short[] replace = new short[count];
						for (int i = 0; i < count; i++)
						{
							find[i] = (short) in.readUnsignedShort();
							replace[i] = (short) in.readUnsignedShort();
						}
						item.setColorFind(find);
						item.setColorReplace(replace);
						break;
					}
					default:
						if (opcode >= 30 && opcode < 40)
						{
							in.readString();
						}
						else if (opcode >= 100 && opcode < 110)
						{
							if (item.getStackIds() == null)
							{
								item.setStackIds(new int[10]);
							}
							item.getStackIds()[opcode - 100] = in.readUnsignedShort();
							in.readUnsignedShort();
						}
						else
						{
							return null;
						}
				}
			}
		}
		catch (RuntimeException e)
		{
			return null;
		}
	}
}
