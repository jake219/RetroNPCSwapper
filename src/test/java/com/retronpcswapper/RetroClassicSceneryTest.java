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

import com.retronpcswapper.inject.RetroMesh;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.GameObject;
import net.runelite.api.GroundObject;
import net.runelite.api.WallObject;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The scenery SceneryGenerator writes: its five groups, their toggles, how each placement is told apart, and what stays live. */
public class RetroClassicSceneryTest
{
	private static final RetroNpcConfig DEFAULTS = new RetroNpcConfig()
	{
	};

	private static final List<Set<RetroScenery>> GROUPS = List.of(RetroScenery.CLASSIC_FURNITURE,
		RetroScenery.CLASSIC_ACCESS, RetroScenery.CLASSIC_NATURE, RetroScenery.CLASSIC_WALLS, RetroScenery.CLASSIC_DECOR);

	@Test
	public void testTheGroupsAreFilledAndApart()
	{
		assertTrue(RetroScenery.CLASSIC_FURNITURE.size() > 50);
		assertTrue(RetroScenery.CLASSIC_ACCESS.size() > 5);
		assertTrue(RetroScenery.CLASSIC_NATURE.size() > 10);
		assertTrue(RetroScenery.CLASSIC_WALLS.size() > 20);
		assertTrue(RetroScenery.CLASSIC_DECOR.size() > 3);

		Set<RetroScenery> seen = EnumSet.noneOf(RetroScenery.class);
		for (Set<RetroScenery> group : GROUPS)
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
		for (Set<RetroScenery> group : GROUPS)
		{
			for (RetroScenery scenery : group)
			{
				for (int id : scenery.getObjectIds())
				{
					assertEquals("object " + id, scenery, RetroScenery.forObject(id, scenery.placement));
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
		assertTrue(DEFAULTS.swapClassicWalls());
		assertTrue(DEFAULTS.swapClassicDecor());

		Set<RetroScenery> wanted = RetroNpcSwapperPlugin.wantedScenery(DEFAULTS);
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_FURNITURE));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_ACCESS));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_NATURE));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_WALLS));
		assertTrue(wanted.containsAll(RetroScenery.CLASSIC_DECOR));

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

	@Test
	public void testTheGroupsHoldTheirPlacements()
	{
		for (RetroScenery scenery : RetroScenery.CLASSIC_WALLS)
		{
			assertTrue(scenery.name(), scenery.placement == RetroScenery.Placement.WALL
				|| scenery.placement == RetroScenery.Placement.DIAGONAL_WALL);
		}
		for (RetroScenery scenery : RetroScenery.CLASSIC_DECOR)
		{
			assertTrue(scenery.name(), scenery.placement == RetroScenery.Placement.WALL_DECORATION
				|| scenery.placement == RetroScenery.Placement.GROUND_DECORATION);
		}
	}

	/** A straight wall is hidden; its corner pieces, drawn from models of their own, are not. */
	@Test
	public void testADoorIsHiddenOnlyAsAStraightWall()
	{
		RetroScenery door = first(RetroScenery.Placement.WALL);
		int id = door.getObjectIds()[0];
		Set<RetroScenery> active = EnumSet.of(door);
		assertTrue(RetroScenerySwapper.shouldHide(wall(id, config(0, 0)), active));
		assertTrue(RetroScenerySwapper.shouldHide(wall(id, config(0, 3)), active));
		assertFalse(RetroScenerySwapper.shouldHide(wall(id, config(2, 0)), active));
		assertFalse(RetroScenerySwapper.shouldHide(wall(id, config(1, 0)), active));
	}

	@Test
	public void testADiagonalWallIsAGameObjectOfType9()
	{
		RetroScenery diagonal = first(RetroScenery.Placement.DIAGONAL_WALL);
		int id = diagonal.getObjectIds()[0];
		Set<RetroScenery> active = EnumSet.of(diagonal);
		assertTrue(RetroScenerySwapper.shouldHide(gameObject(id, config(9, 1)), active));
		// A stand-in is a game object with no placement bits, and must never hide itself
		assertFalse(RetroScenerySwapper.shouldHide(gameObject(id, 0), active));
	}

	@Test
	public void testAGroundDecorationIsHiddenOnlyOnTheGround()
	{
		RetroScenery ground = first(RetroScenery.Placement.GROUND_DECORATION);
		int id = ground.getObjectIds()[0];
		Set<RetroScenery> active = EnumSet.of(ground);
		assertTrue(RetroScenerySwapper.shouldHide(groundObject(id, config(22, 2)), active));
		assertFalse(RetroScenerySwapper.shouldHide(gameObject(id, config(10, 0)), active));
	}

	private static RetroScenery first(RetroScenery.Placement placement)
	{
		for (RetroScenery scenery : RetroScenery.values())
		{
			if (scenery.placement == placement && scenery.name().startsWith("CLASSIC_"))
			{
				return scenery;
			}
		}
		throw new AssertionError("No generated scenery placed as " + placement);
	}

	private static int config(int type, int orientation)
	{
		return orientation << 6 | type;
	}

	private static WallObject wall(int id, int config)
	{
		WallObject wall = mock(WallObject.class);
		when(wall.getId()).thenReturn(id);
		when(wall.getConfig()).thenReturn(config);
		return wall;
	}

	private static GameObject gameObject(int id, int config)
	{
		GameObject gameObject = mock(GameObject.class);
		when(gameObject.getId()).thenReturn(id);
		when(gameObject.getConfig()).thenReturn(config);
		return gameObject;
	}

	private static GroundObject groundObject(int id, int config)
	{
		GroundObject ground = mock(GroundObject.class);
		when(ground.getId()).thenReturn(id);
		when(ground.getConfig()).thenReturn(config);
		return ground;
	}

	/** The other leaf of a double door is the same model mirrored, and gets a mirrored stand-in. */
	@Test
	public void testMirroredSceneryIsBundledAndStill()
	{
		int mirrored = 0;
		for (RetroScenery scenery : RetroScenery.values())
		{
			if (scenery.mirrored)
			{
				mirrored++;
				assertEquals(scenery.name(), RetroScenery.Source.BUNDLE, scenery.source);
				assertFalse(scenery.name(), scenery.isAnimated());
			}
		}
		assertTrue("Some door and gate leaves are mirrored", mirrored > 0);
	}

	/** Mirroring flips z and swaps each face's first and third corners, so the face still faces out. */
	@Test
	public void testMirroringFlipsZAndKeepsFacesFacingOut()
	{
		RetroMesh mesh = new RetroMesh(1, 0, new float[]{0, 10, 0}, new float[]{0, 0, 0}, new float[]{5, 5, -7},
			new int[]{0}, new int[]{1}, new int[]{2}, new short[]{100}, null, null, null, null, null, null, null, null, null);
		RetroMesh mirrored = RetroScenerySwapper.mirror(mesh);

		assertArrayEquals(new float[]{-5, -5, 7}, mirrored.getVerticesZ(), 0);
		assertArrayEquals(new int[]{2}, mirrored.getFaceIndices1());
		assertArrayEquals(new int[]{0}, mirrored.getFaceIndices3());
		assertArrayEquals(mesh.getVerticesZ(), RetroScenerySwapper.mirror(mirrored).getVerticesZ(), 0);
	}

	/** As in the 2005 client, a recolour pair retextures a textured face and recolours a flat one. */
	@Test
	public void testARecolourRetexturesATexturedFace()
	{
		RetroMesh door = new RetroMesh(1, 0, new float[]{0, 1, 0, 1}, new float[]{0, 0, 1, 1}, new float[]{0, 0, 0, 0},
			new int[]{0, 1}, new int[]{1, 2}, new int[]{2, 3}, new short[]{127, 2},
			null, null, null, new short[]{2, -1}, null, null, null, null, null);
		RetroMesh recoloured = RetroScenerySwapper.recolor(door, new short[]{2}, new short[]{0});

		// The textured face's rock (2) becomes the wooden door (0); the flat face of colour 2 is recoloured
		assertArrayEquals(new short[]{0, -1}, recoloured.getFaceTextures());
		assertArrayEquals(new short[]{127, 0}, recoloured.getFaceColors());
	}
}
