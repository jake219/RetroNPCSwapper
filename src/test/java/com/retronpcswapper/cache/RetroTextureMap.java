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

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.runelite.cache.SpriteManager;
import net.runelite.cache.TextureManager;
import net.runelite.cache.definitions.ModelDefinition;
import net.runelite.cache.definitions.SpriteDefinition;
import net.runelite.cache.definitions.TextureDefinition;
import net.runelite.cache.fs.Store;

/**
 * Dev-only: what each texture of a 2005 cache is in the live cache, for the bundle.
 *
 * <p>Most of the 2005 texture list survives at the same ids - 0, 2 and 37 among them, which the
 * guard's head and the 2005 doors use - but not all of it. 2005 texture 1, water, is live 24; and
 * 2005 textures 10, 33, 34, 38, 40 to 43, 45 and 47 - bushes, fern and palm leaves, a cabbage -
 * are nowhere in the live list, whose ids there hold other things: live 40 is lava, and a 2005 plant
 * drawn with it burns orange. So each 2005 texture is matched by its pixels to the live one it
 * still is, and a face whose texture is gone is drawn flat in that texture's average colour.
 *
 * <p>Matching compares both images at 32x32, by mean channel difference over the pixels opaque in
 * both, plus a penalty for differing coverage. Anything under {@link #SAME_TEXTURE} is the same
 * image; the closest live match of a gone texture is over 20.
 */
final class RetroTextureMap
{
	/** Index 0's sixth file in a 2005 cache: textures.jag. */
	private static final int TEXTURES_ARCHIVE = 6;

	private static final int SAMPLE = 32;
	private static final double SAME_TEXTURE = 12;

	/** Under this, the live texture at the same id is the 2005 one retouched rather than another picture. */
	private static final double RETOUCHED = 30;

	/** The live texture each 2005 one is, or -1 for one that is gone. */
	private final Map<Integer, Integer> live = new HashMap<>();

	/** The average colour, as a client HSL, of each 2005 texture that is gone. */
	private final Map<Integer, Short> flat = new HashMap<>();

	private RetroTextureMap()
	{
	}

	static RetroTextureMap build(RetroCacheReader retro, Store store) throws IOException
	{
		Map<Integer, int[]> old = decode(retro);
		Map<Integer, int[]> current = liveTextures(store);

		RetroTextureMap map = new RetroTextureMap();
		for (Map.Entry<Integer, int[]> texture : old.entrySet())
		{
			int id = texture.getKey();
			int best = -1;
			double bestDistance = Double.MAX_VALUE;
			for (Map.Entry<Integer, int[]> candidate : current.entrySet())
			{
				double distance = distance(texture.getValue(), candidate.getValue());
				// Prefer the same id on a tie
				if (distance < bestDistance || (distance == bestDistance && candidate.getKey() == id))
				{
					best = candidate.getKey();
					bestDistance = distance;
				}
			}
			double sameIdDistance = current.containsKey(id) ? distance(texture.getValue(), current.get(id)) : Double.MAX_VALUE;

			if (bestDistance < SAME_TEXTURE)
			{
				map.live.put(id, best);
			}
			else if (sameIdDistance < RETOUCHED)
			{
				// The same picture touched up: 8's leaves, 17's rain, 21's thatch, 30's branches
				map.live.put(id, id);
			}
			else
			{
				map.live.put(id, -1);
				map.flat.put(id, averageHsl(texture.getValue()));
			}
		}
		return map;
	}

	/**
	 * Points a decoded 2005 model's textured faces at the live textures they are, and draws the
	 * ones whose texture is gone flat in its average colour.
	 */
	void apply(ModelDefinition model)
	{
		if (model.faceTextures == null)
		{
			return;
		}

		for (int face = 0; face < model.faceCount; face++)
		{
			int texture = model.faceTextures[face];
			if (texture < 0)
			{
				continue;
			}

			Integer target = live.get(texture);
			if (target != null && target >= 0)
			{
				model.faceTextures[face] = target.shortValue();
				continue;
			}

			// Gone, or never in the 2005 list: flat, in its colour where it had one
			model.faceTextures[face] = -1;
			if (model.textureCoords != null)
			{
				model.textureCoords[face] = -1;
			}
			Short colour = flat.get(texture);
			model.faceColors[face] = colour != null ? colour : model.faceColors[face];
		}
	}

	/** Whether any face of a decoded 2005 model uses a texture the live cache no longer has. */
	boolean hasGoneTexture(ModelDefinition model)
	{
		if (model.faceTextures == null)
		{
			return false;
		}
		for (short texture : model.faceTextures)
		{
			if (texture >= 0 && liveTexture(texture) < 0)
			{
				return true;
			}
		}
		return false;
	}

	/** The live texture a 2005 one is, or -1 when it is gone. For tests and the generator's log. */
	int liveTexture(int retroTexture)
	{
		return live.getOrDefault(retroTexture, -1);
	}

	/**
	 * The 2005 textures, sampled: each is an indexed sprite in textures.jag, "N.dat" with its
	 * palette and size in "index.dat".
	 */
	private static Map<Integer, int[]> decode(RetroCacheReader retro) throws IOException
	{
		byte[] archive = retro.readFile(0, TEXTURES_ARCHIVE);
		Map<String, byte[]> files = retro.readArchive(archive);
		byte[] index = files.get(String.valueOf(RetroCacheReader.hashFileName("index.dat")));
		if (index == null)
		{
			throw new IOException("textures.jag has no index.dat");
		}

		Map<Integer, int[]> textures = new HashMap<>();
		for (int id = 0; id < 256; id++)
		{
			byte[] data = files.get(String.valueOf(RetroCacheReader.hashFileName(id + ".dat")));
			if (data == null)
			{
				continue;
			}

			int at = u16(data, 0);
			int maxWidth = u16(index, at);
			int maxHeight = u16(index, at + 2);
			int paletteSize = index[at + 4] & 0xFF;
			at += 5;
			int[] palette = new int[paletteSize];
			for (int c = 1; c < paletteSize; c++)
			{
				palette[c] = 0xFF000000 | (index[at] & 0xFF) << 16 | (index[at + 1] & 0xFF) << 8 | (index[at + 2] & 0xFF);
				at += 3;
			}
			int offsetX = index[at] & 0xFF;
			int offsetY = index[at + 1] & 0xFF;
			int width = u16(index, at + 2);
			int height = u16(index, at + 4);
			boolean columnMajor = (index[at + 6] & 0xFF) != 0;

			int[] pixels = new int[maxWidth * maxHeight];
			int read = 2;
			for (int i = 0; i < width * height; i++)
			{
				int x = columnMajor ? i / height : i % width;
				int y = columnMajor ? i % height : i / width;
				int colour = data[read++] & 0xFF;
				pixels[(y + offsetY) * maxWidth + x + offsetX] = colour == 0 ? 0 : palette[colour];
			}
			textures.put(id, sample(pixels, maxWidth, maxHeight));
		}
		return textures;
	}

	private static Map<Integer, int[]> liveTextures(Store store) throws IOException
	{
		TextureManager textures = new TextureManager(store);
		textures.load();
		SpriteManager sprites = new SpriteManager(store);
		sprites.load();

		Map<Integer, int[]> out = new HashMap<>();
		for (TextureDefinition texture : textures.getTextures())
		{
			if (texture.getFileIds() == null || texture.getFileIds().length == 0)
			{
				continue;
			}
			SpriteDefinition sprite = sprites.findSprite(texture.getFileIds()[0], 0);
			if (sprite != null && sprite.getPixels() != null)
			{
				out.put(texture.getId(), sample(sprite.getPixels(), sprite.getWidth(), sprite.getHeight()));
			}
		}
		return out;
	}

	/** An image as SAMPLE x SAMPLE ARGB, by nearest pixel; a zero pixel is transparent. */
	private static int[] sample(int[] pixels, int width, int height)
	{
		int[] out = new int[SAMPLE * SAMPLE];
		for (int y = 0; y < SAMPLE; y++)
		{
			for (int x = 0; x < SAMPLE; x++)
			{
				int pixel = pixels[(y * height / SAMPLE) * width + x * width / SAMPLE];
				out[y * SAMPLE + x] = (pixel & 0xFFFFFF) == 0 ? 0 : pixel | 0xFF000000;
			}
		}
		return out;
	}

	private static double distance(int[] a, int[] b)
	{
		double total = 0;
		int both = 0;
		int coverageA = 0;
		int coverageB = 0;
		for (int i = 0; i < a.length; i++)
		{
			boolean opaqueA = a[i] != 0;
			boolean opaqueB = b[i] != 0;
			coverageA += opaqueA ? 1 : 0;
			coverageB += opaqueB ? 1 : 0;
			if (opaqueA && opaqueB)
			{
				total += Math.abs((a[i] >> 16 & 0xFF) - (b[i] >> 16 & 0xFF))
					+ Math.abs((a[i] >> 8 & 0xFF) - (b[i] >> 8 & 0xFF))
					+ Math.abs((a[i] & 0xFF) - (b[i] & 0xFF));
				both++;
			}
		}
		if (both == 0)
		{
			return Double.MAX_VALUE;
		}
		return total / (both * 3.0) + 50.0 * Math.abs(coverageA - coverageB) / a.length;
	}

	/** The average opaque colour of a sampled texture, as the client's 16-bit HSL. */
	static short averageHsl(int[] pixels)
	{
		long r = 0;
		long g = 0;
		long b = 0;
		int count = 0;
		for (int pixel : pixels)
		{
			if (pixel != 0)
			{
				r += pixel >> 16 & 0xFF;
				g += pixel >> 8 & 0xFF;
				b += pixel & 0xFF;
				count++;
			}
		}
		if (count == 0)
		{
			return 0;
		}
		return rgbToHsl((int) (r / count), (int) (g / count), (int) (b / count));
	}

	/** RGB to the client's HSL: hue in 6 bits, saturation in 3, lightness in 7. */
	static short rgbToHsl(int red, int green, int blue)
	{
		double r = red / 256.0;
		double g = green / 256.0;
		double b = blue / 256.0;
		double max = Math.max(r, Math.max(g, b));
		double min = Math.min(r, Math.min(g, b));
		double lightness = (min + max) / 2;
		double hue = 0;
		double saturation = 0;
		if (max != min)
		{
			saturation = lightness < 0.5 ? (max - min) / (max + min) : (max - min) / (2 - max - min);
			if (r == max)
			{
				hue = (g - b) / (max - min);
			}
			else if (g == max)
			{
				hue = 2 + (b - r) / (max - min);
			}
			else
			{
				hue = 4 + (r - g) / (max - min);
			}
		}
		hue /= 6;
		if (hue < 0)
		{
			hue += 1;
		}
		int h = Math.min(63, (int) (hue * 64));
		int s = Math.min(7, (int) (saturation * 8));
		int l = Math.min(127, (int) (lightness * 128));
		return (short) (h << 10 | s << 7 | l);
	}

	private static int u16(byte[] data, int at)
	{
		return (data[at] & 0xFF) << 8 | (data[at + 1] & 0xFF);
	}
}
