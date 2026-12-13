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

import java.util.EnumSet;
import java.util.Set;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The scenery SceneryGenerator writes: its three groups, their toggles, and what stays live. */
public class RetroClassicSceneryTest
{
	private static final RetroNpcConfig DEFAULTS = new RetroNpcConfig()
	{
	};

	@Test
	public void testTheGroupsAreFilledAndApart()
	{
		assertTrue(RetroScenery.CLASSIC_FURNITURE.size() > 50);
		assertTrue(RetroScenery.CLASSIC_ACCESS.size() > 10);
		assertTrue(RetroScenery.CLASSIC_NATURE.size() > 10);

		Set<RetroScenery> seen = EnumSet.noneOf(RetroScenery.class);
		for (Set<RetroScenery> group : java.util.List.of(RetroScenery.CLASSIC_FURNITURE,
			RetroScenery.CLASSIC_ACCESS, RetroScenery.CLASSIC_NATURE))
		{
			for (RetroScenery scenery : group)
			{
				assertTrue(scenery + " is in two groups", seen.add(scenery));
				assertTrue(scenery.name(), scenery.name().startsWith("CLASSIC_"));
				assertFalse(scenery.name(), scenery.isHideOnly());
				assertFalse(scenery + " should stand still", scenery.isAnimated());
			}
		}
	}

	@Test
	public void testEveryGeneratedObjectResolvesToItsEntry()
	{
		for (Set<RetroScenery> group : java.util.List.of(RetroScenery.CLASSIC_FURNITURE,
			RetroScenery.CLASSIC_ACCESS, RetroScenery.CLASSIC_NATURE))
		{
			for (RetroScenery scenery : group)
			{
				for (int id : scenery.getObjectIds())
				{
					assertEquals("object " + id, scenery, RetroScenery.forObject(id));
				}
			}
		}
	}

	@Test
	public void testTheTogglesDefaultOnAndOwnTheirGroups()
	{
		assertTrue(DEFAULTS.swapClassicFurniture());
		assertTrue(DEFAULTS.swapClassicAccess());
		assertTrue(DEFAULTS.swapClassicNature());

		Set<RetroScenery> wanted = RetroNpcSwapperPlugin.wantedScenery(DEFAULTS);
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_FURNITURE));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_ACCESS));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_NATURE));

		RetroNpcConfig noFurniture = new RetroNpcConfig()
		{
			@Override
			public boolean swapClassicFurniture()
			{
				return false;
			}
		};
		Set<RetroScenery> without = RetroNpcSwapperPlugin.wantedScenery(noFurniture);
		for (RetroScenery scenery : RetroScenery.CLASSIC_FURNITURE)
		{
			assertFalse(scenery.name(), without.contains(scenery));
		}
		assertTrue(without.containsAll(RetroScenery.CLASSIC_ACCESS));
	}

	@Test
	public void testTheHandWrittenSceneryKeepsItsObjects()
	{
		assertEquals(RetroScenery.WELL, RetroScenery.forObject(ObjectID.WELL));
		assertEquals(RetroScenery.OAK_TREE, RetroScenery.forObject(ObjectID.OAKTREE));
		assertEquals(RetroScenery.PICNIC_BENCH, RetroScenery.forObject(ObjectID.PICNICBENCH));
		assertNull(RetroScenery.forObject(ObjectID.OAKTREE_STUMP));
		assertNull(RetroScenery.forObject(ObjectID.MAGIC_TREE_STUMP));
	}
}
