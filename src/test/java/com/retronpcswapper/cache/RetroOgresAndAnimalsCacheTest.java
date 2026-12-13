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

import com.retronpcswapper.RetroNpcData;
import com.retronpcswapper.RetroNpcMapping;
import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.io.ByteArrayInputStream;
import net.runelite.cache.IndexType;
import net.runelite.cache.definitions.ModelDefinition;
import net.runelite.cache.definitions.loaders.ModelLoader;
import net.runelite.cache.fs.Archive;
import net.runelite.cache.fs.Store;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

/**
 * The ogres, skavids, rats, penguins, mountain goats and kittens, whose 2005 meshes survive in live,
 * and the Nov-2005 trolls, whose kit is bundled.
 */
public class RetroOgresAndAnimalsCacheTest
{
	private static final File FEB_DIR = new File("retrocache/2005cache");
	private static final File NOV_DIR = new File("retrocache/nov2005cache");

	// def, name, archetype
	private static final Object[][] FEB_DEFINITIONS = {
		{114, "Ogre", RetroNpcMapping.OGRE},
		{862, "City guard", RetroNpcMapping.OGRE_CITY_GUARD},
		{857, "Ogre guard", RetroNpcMapping.OGRE_GUARD},
		{853, "Og", RetroNpcMapping.OGRE_GUARD},
		{852, "Ogre chieftain", RetroNpcMapping.OGRE_CHIEFTAIN},
		{856, "Gorad", RetroNpcMapping.OGRE_CHIEFTAIN},
		{870, "Enclave guard", RetroNpcMapping.OGRE_CHIEFTAIN},
		{871, "Ogre shaman", RetroNpcMapping.OGRE_SHAMAN},
		{873, "Ogre trader", RetroNpcMapping.OGRE},
		{874, "Ogre merchant", RetroNpcMapping.OGRE},
		{129, "Skavid", RetroNpcMapping.SKAVID},
		{864, "Mad skavid", RetroNpcMapping.MAD_SKAVID},
		{47, "Rat", RetroNpcMapping.RAT},
		{88, "Dungeon rat", RetroNpcMapping.GIANT_RAT_GRAY},
		{131, "Penguin", RetroNpcMapping.PENGUIN},
		{1094, "Mountain Goat", RetroNpcMapping.MOUNTAIN_GOAT},
		{1140, "Mountain Goat", RetroNpcMapping.MOUNTAIN_GOAT_LARGE},
		{1141, "Mountain Goat", RetroNpcMapping.MOUNTAIN_GOAT_SMALL},
		{1093, "Billy", RetroNpcMapping.MOUNTAIN_GOAT_BILLY},
		{760, "Kitten", RetroNpcMapping.KITTEN},
		{762, "Kitten", RetroNpcMapping.KITTEN_LIGHT},
		{763, "Kitten", RetroNpcMapping.KITTEN_BROWN},
		{764, "Kitten", RetroNpcMapping.KITTEN_BLACK},
		{765, "Kitten", RetroNpcMapping.KITTEN_BROWN_GREY},
		{766, "Kitten", RetroNpcMapping.KITTEN_BLUE_GREY}};

	private static final Object[][] NOV_DEFINITIONS = {
		{1101, "Thrower Troll", RetroNpcMapping.THROWER_TROLL_1},
		{1102, "Thrower Troll", RetroNpcMapping.THROWER_TROLL_2},
		{1103, "Thrower Troll", RetroNpcMapping.THROWER_TROLL_3},
		{1104, "Thrower Troll", RetroNpcMapping.THROWER_TROLL_4},
		{1105, "Thrower Troll", RetroNpcMapping.THROWER_TROLL_5},
		{1106, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_1},
		{1107, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_2},
		{1108, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_3},
		{1109, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_4},
		{1110, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_5},
		{1111, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_6},
		{1112, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_7},
		{1138, "Mountain Troll", RetroNpcMapping.MOUNTAIN_TROLL_8},
		{1115, "Troll General", RetroNpcMapping.TROLL_GENERAL_1},
		{1116, "Troll General", RetroNpcMapping.TROLL_GENERAL_2},
		{1117, "Troll General", RetroNpcMapping.TROLL_GENERAL_3},
		{1118, "Troll Spectator", RetroNpcMapping.MOUNTAIN_TROLL_1},
		{1560, "Ice Troll", RetroNpcMapping.ICE_TROLL_1},
		{1561, "Ice Troll", RetroNpcMapping.ICE_TROLL_2},
		{1562, "Ice Troll", RetroNpcMapping.ICE_TROLL_3},
		{1563, "Ice Troll", RetroNpcMapping.ICE_TROLL_4},
		{1564, "Ice Troll", RetroNpcMapping.ICE_TROLL_5},
		{1565, "Ice Troll", RetroNpcMapping.ICE_TROLL_6},
		{1566, "Ice Troll", RetroNpcMapping.ICE_TROLL_7},
		{1935, "Ice troll", RetroNpcMapping.ICE_TROLL_GUARD},
		{1933, "Troll child", RetroNpcMapping.TROLL_CHILD},
		{1934, "Troll child", RetroNpcMapping.TROLL_CHILD_CRYING},
		{1948, "Troll father", RetroNpcMapping.TROLL_FATHER},
		{1950, "Troll mother", RetroNpcMapping.TROLL_MOTHER},
		{1819, "Mountain Goat", RetroNpcMapping.MOUNTAIN_GOAT_BILLY},
		{1820, "Mountain Goat", RetroNpcMapping.MOUNTAIN_GOAT_CAMP},
		{224, "Dungeon rat", RetroNpcMapping.GIANT_RAT_GRAY.withScale(64, 64)}};

	private static final int[] MESHES = {2874, 2876, 2877, 2878, 2879, 2880, 2999, 2927, 3003, 3783, 3785, 3787, 3010, 3006};

	@Test
	public void testArchetypesAreTheirFeb2005Definitions() throws Exception
	{
		assumeTrue("2005 cache not present at " + FEB_DIR, FEB_DIR.exists());
		assertDefinitions(NpcMappingGenerator.decodeDefinitions(FEB_DIR), FEB_DEFINITIONS);
	}

	@Test
	public void testArchetypesAreTheirNov2005Definitions() throws Exception
	{
		assumeTrue("Nov-2005 cache not present at " + NOV_DIR, NOV_DIR.exists());
		assertDefinitions(NpcMappingGenerator.decodeDefinitions(NOV_DIR), NOV_DEFINITIONS);
	}

	/** Every mesh those definitions name is still in the live cache, which is why none is bundled. */
	@Test
	public void testTheMeshesAreIdenticalInLive() throws Exception
	{
		assumeTrue("2005 cache not present at " + FEB_DIR, FEB_DIR.exists());
		File liveDir = RetroAssetGenerator.resolveLiveCacheDir();
		assumeTrue("live cache not found", liveDir != null);

		RetroCacheReader reader = new RetroCacheReader(FEB_DIR);
		assertTrue("could not open the 2005 cache", reader.init());
		try (Store store = new Store(liveDir))
		{
			store.load();
			for (int id : MESHES)
			{
				Archive archive = store.getIndex(IndexType.MODELS).getArchive(id);
				assertNotNull("live archive " + id, archive);
				ModelDefinition live =
					new ModelLoader().load(id, archive.decompress(store.getStorage().loadArchive(archive)));
				byte[] raw = reader.readFile(1, id);
				assertNotNull("2005 model " + id, raw);
				ModelDefinition retro = new ModelLoader().load(id,
					new GZIPInputStream(new ByteArrayInputStream(raw)).readAllBytes());
				assertArrayEquals("x " + id, retro.vertexX, live.vertexX);
				assertArrayEquals("y " + id, retro.vertexY, live.vertexY);
				assertArrayEquals("z " + id, retro.vertexZ, live.vertexZ);
				assertArrayEquals("face a " + id, retro.faceIndices1, live.faceIndices1);
				assertArrayEquals("face b " + id, retro.faceIndices2, live.faceIndices2);
				assertArrayEquals("face c " + id, retro.faceIndices3, live.faceIndices3);
				assertArrayEquals("colours " + id, retro.faceColors, live.faceColors);
				// Per vertex rather than getVertexGroups: the grouped view is sized from whatever else
				// the loader saw, and 2874 comes back three groups longer in live with every label equal
				assertArrayEquals("rig " + id, retro.packedVertexGroups, live.packedVertexGroups);
			}
		}
		finally
		{
			reader.close();
		}
	}

	private static void assertDefinitions(Map<Integer, RetroNpcDefinition> defs, Object[][] rows)
	{
		for (Object[] row : rows)
		{
			RetroNpcDefinition def = defs.get((int) row[0]);
			RetroNpcData data = (RetroNpcData) row[2];
			assertNotNull("def " + row[0], def);
			String label = def.getId() + " " + def.getName();
			assertEquals(row[1], def.getName());
			assertArrayEquals(label, def.getModels(), data.getRetroModelIds());
			assertArrayEquals(label, orEmpty(def.getOriginalColors()), data.getOriginalColors());
			assertArrayEquals(label, orEmpty(def.getReplacementColors()), data.getReplacementColors());
			assertEquals(label, def.getStanceAnimation(), data.getIdleAnimationId());
			assertEquals(label, def.getWalkAnimation(), data.getWalkAnimationId());
			assertEquals(label, def.getScaleXZ(), data.getScaleXZ());
			assertEquals(label, def.getScaleY(), data.getScaleY());
		}
	}

	private static short[] orEmpty(short[] colors)
	{
		return colors == null ? new short[0] : Arrays.copyOf(colors, colors.length);
	}
}
