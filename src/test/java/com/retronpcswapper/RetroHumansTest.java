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
package com.retronpcswapper;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.retronpcswapper.inject.ClasspathAssetSource;
import com.retronpcswapper.inject.RetroAssetBundle;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.NpcID;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * The humans read from retro-humans.json: each lands on its ids, none displaces a hand-built
 * archetype, and the bundle holds every part and clip they need.
 */
public class RetroHumansTest
{
	private static List<RetroHumanEntry> humans;
	private static RetroAssetBundle bundle;

	@BeforeClass
	public static void setUp() throws Exception
	{
		Gson gson = new Gson();
		try (InputStream in = RetroNpcSwapperPlugin.class.getResourceAsStream("npc-mappings.json"))
		{
			assertNotNull(in);
			RetroNpcMapping.load(gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
				new TypeToken<List<RetroNpcMappingEntry>>() {}.getType()));
		}
		try (InputStream in = RetroNpcSwapperPlugin.class.getResourceAsStream("retro-humans.json"))
		{
			assertNotNull("retro-humans.json must ship", in);
			humans = gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
				new TypeToken<List<RetroHumanEntry>>() {}.getType());
		}
		RetroNpcMapping.loadHumans(humans);
		bundle = new ClasspathAssetSource().load();
	}

	@Test
	public void testTheResourceIsNotEmpty()
	{
		assertTrue("retro-humans.json should describe hundreds of definitions", humans.size() > 400);
	}

	@Test
	public void testAManIsTheFeb2005Man()
	{
		RetroNpcData man = RetroNpcMapping.get(NpcID.MAN, "Man");
		assertNotNull(man);
		assertEquals(RetroNpcCategory.HUMANS, man.getCategory());
		assertArrayEquals(new int[]{215, 246, 292, 151, 176, 254, 181}, man.getRetroModelIds());
		assertArrayEquals(new short[]{25238, 8741}, man.getOriginalColors());
		assertArrayEquals(new short[]{10508, 10508}, man.getReplacementColors());
	}

	@Test
	public void testAWomanKeepsHerFeb2005Colors()
	{
		RetroNpcData woman = RetroNpcMapping.get(NpcID.WOMAN, "Woman");
		assertNotNull(woman);
		assertEquals(RetroNpcCategory.HUMANS, woman.getCategory());
		assertArrayEquals(new short[]{25238, 8741, -22464}, woman.getOriginalColors());
	}

	@Test
	public void testTheHandBuiltHumansKeepTheirArchetypes()
	{
		assertSame("Romeo", RetroNpcMapping.ROMEO, RetroNpcMapping.get(NpcID.ROMEO, "Romeo"));
		assertSame("Sir Prysin", RetroNpcMapping.SIR_PRYSIN, RetroNpcMapping.get(NpcID.SIR_PRYSIN, "Sir Prysin"));
		assertEquals("Guard", RetroNpcCategory.GUARDS, RetroNpcMapping.get(NpcID.GUARD1, "Guard").getCategory());
	}

	@Test
	public void testEveryHumanIsDrawnAsItsOwnDefinition()
	{
		for (RetroHumanEntry entry : humans)
		{
			for (int id : entry.getNpcIds())
			{
				RetroNpcData data = RetroNpcMapping.get(id, entry.getName());
				assertNotNull(entry.getName() + " " + id + " should be mapped", data);
				if (data.getCategory() == RetroNpcCategory.HUMANS)
				{
					assertArrayEquals(entry.getName() + " " + id, entry.getModelIds(), data.getRetroModelIds());
				}
			}
		}
	}

	@Test
	public void testEveryHumanStandsAndWalksAsAHuman()
	{
		for (RetroHumanEntry entry : humans)
		{
			assertTrue(entry.getName(), entry.getIdleAnim() == 808 || entry.getIdleAnim() == 813);
			assertEquals(entry.getName(), 819, entry.getWalkAnim());
		}
	}

	@Test
	public void testTheBundleHoldsEveryPartAndClip()
	{
		Set<Integer> missing = new HashSet<>();
		for (RetroHumanEntry entry : humans)
		{
			for (int part : entry.getModelIds())
			{
				if (bundle.getMesh(part) == null)
				{
					missing.add(part);
				}
			}
		}
		assertTrue("Parts missing from retro-assets.dat: " + missing, missing.isEmpty());

		for (int clip : new int[]{808, 813, 819, 836, 1156, 386, 390, 395, 401, 422, 423, 424, 426, 428, 435, 711})
		{
			assertNotNull("clip " + clip, bundle.getClip(clip));
		}
	}

	/** The banker's collar lies on his shirt, and 2005 drew it on top by priority; it is lifted in front. */
	@Test
	public void testTheBankersCollarIsPaintedOverHisShirt()
	{
		RetroNpcData banker = RetroNpcMapping.get(NpcID.BANKER1, "Banker");
		assertNotNull(banker);
		if (banker.getCategory() == RetroNpcCategory.HUMANS)
		{
			int[] pairs = banker.getPaintedOver();
			boolean collar = false;
			for (int pair = 0; pair + 1 < pairs.length; pair += 2)
			{
				collar |= pairs[pair] == 292 && pairs[pair + 1] == 320;
			}
			assertTrue("collar 320 over shirt 292", collar);
		}
	}

	@Test
	public void testEveryPaintedPairNamesTwoOfItsParts()
	{
		for (RetroHumanEntry entry : humans)
		{
			int[] pairs = entry.getPaintedOver();
			if (pairs == null)
			{
				continue;
			}
			assertEquals(entry.getName(), 0, pairs.length % 2);
			Set<Integer> parts = new HashSet<>();
			for (int part : entry.getModelIds())
			{
				parts.add(part);
			}
			for (int part : pairs)
			{
				assertTrue(entry.getName() + " part " + part, parts.contains(part));
			}
		}
	}
}
