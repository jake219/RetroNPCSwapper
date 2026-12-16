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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.gameval.ObjectID;
import net.runelite.cache.IndexType;
import net.runelite.cache.ObjectManager;
import net.runelite.cache.definitions.ModelDefinition;
import net.runelite.cache.definitions.ObjectDefinition;
import net.runelite.cache.definitions.loaders.ModelLoader;
import net.runelite.cache.fs.Archive;
import net.runelite.cache.fs.Store;

/**
 * Dev-only tool that writes the generated part of {@code RetroScenery} and the meshes
 * {@link RetroAssetGenerator} bundles for it: every Feb-2005 scenery model whose live object, at
 * the same id and of the same name, now draws something that looks different.
 *
 * <p>Each placement type a definition has a model for is its own candidate: a door's straight
 * model (type 0) and its diagonal one (type 9) are separate entries. Kept to the ones a stand-in
 * reproduces faithfully: straight walls, diagonal walls, wall decorations, centrepieces and ground
 * decorations, not the wall corners or the roofs; no scale, offset, mirroring, ground contouring or
 * animation in 2005; and no varbit or varp switching it live - a switching object is known by its
 * placed id, not the child the client draws. A mirrored object (the other leaf of a double door or
 * gate) gets a mirrored entry of its own, so both leaves of a pair go back together.
 *
 * <p>"Looks different" is {@link #looksDifferent}, on top of a first cut by vertex data - many live
 * meshes are the 2005 one re-exported, and a stand-in for one of those costs a draw for nothing.
 * The quarter turn is only taken on exact-match evidence. Untinted named live copies follow, as
 * the hand-written entries' copies do. Objects the hand-written entries already claim, and the
 * {@link #LEFT_LIVE} ones, are left alone.
 *
 * <p>Run with {@code ./gradlew generateScenery} from the repo root, with the Feb-2005 cache in
 * {@code retrocache/2005cache} and the live cache where {@link RetroAssetGenerator} looks for it,
 * then {@code ./gradlew generateRetroAssets}. Lives in the test sourceSet and never ships.
 */
public class SceneryGenerator
{
	static final Path SCENERY_SOURCE = Paths.get("src/main/java/com/retronpcswapper/RetroScenery.java");
	static final Path ASSET_GENERATOR_SOURCE = Paths.get("src/test/java/com/retronpcswapper/cache/RetroAssetGenerator.java");

	static final String BEGIN = "// BEGIN GENERATED SCENERY";
	static final String END = "// END GENERATED SCENERY";
	static final String SETS_BEGIN = "// BEGIN GENERATED SCENERY SETS";
	static final String SETS_END = "// END GENERATED SCENERY SETS";
	static final String MESHES_BEGIN = "// BEGIN GENERATED SCENERY MESHES";
	static final String MESHES_END = "// END GENERATED SCENERY MESHES";

	private static final int TYPE_CENTREPIECE = 10;

	/**
	 * Objects left live on purpose. The hand-written trees' stumps, which RetroScenerySwapperTest
	 * keeps modern so a felled 2005 oak or magic tree leaves the stump its toggle expects. Then the
	 * ids whose Feb-2005 mesh, drawn beside the live one, is plainly a different thing under the
	 * same name - a placeholder or an earlier piece the id was later given over to: the Troll
	 * Stronghold door (a 2005 stub), the tunnel stairs (a railing), the puzzle ladder top and the
	 * Elemental Workshop stairs top (black boxes), the haunted fountain (a plain basin), the statue
	 * base (steps twice the size), the open manhole (an upright pillar) and the watchtower lever (a
	 * wall switch where a floor lever stands).
	 *
	 * <p>Every candidate was drawn beside its live object to find these; regenerating against a
	 * newer live cache is worth the same look.
	 */
	private static final Set<Integer> LEFT_LIVE = Set.of(ObjectID.OAKTREE_STUMP, ObjectID.MAGIC_TREE_STUMP,
		ObjectID.TROLL_STRONGHOLD_DOOR, ObjectID.TUNNELSTAIRS, ObjectID.TUNNELSTAIRSTOP, ObjectID.PUZZLE_LADDER_TOP,
		ObjectID.ELEMENTAL_WORKSHOP_SPIRALSTAIRSTOP, ObjectID.HAUNTEDFOUNTAIN, ObjectID.STATUE_BASE,
		ObjectID.MANHOLEOPEN, ObjectID.WATCHLEVERUP,
		// The same check over walls and decorations: a 2005 cell door where a wooden door stands (two
		// of them), a stone wall drawn as a plain panel (the dragon secret door), a
		// plain door where a curtain hangs and the reverse, a post where a shanty wall stands, the
		// Black Knights' secret door (a plain panel where rock stands), a scatter where Toban's
		// block lies, and three decorations whose 2005 shape is another thing - the ceiling web,
		// the wall bench and the large ivy
		ObjectID.POSHDOOR, ObjectID.ELFDOOR, ObjectID.DRAGONSECRETDOOR, ObjectID.DESERTDOOR_INACTIVE, ObjectID.INACCASTLEDOUBLEDOORL,
		ObjectID.FAI_VARROCK_SHANTY_WALL_STRONGER_SHARELIGHT, ObjectID.BKSECRETDOOR, ObjectID.TOBANBLOCK,
		ObjectID.CEILINGWEB, ObjectID.WALLBENCH, ObjectID.FAI_VARROCK_IVY_LARGE,
		// And among the unnamed scenery: the pier's shadow on the water, a wooden support twice its
		// 2005 height, an open chest where the pirates' closed one stands, the mill tops, and a
		// 2005 pillar where Varrock's rockslide lies
		ObjectID.PIER_SHADOW_ON_WATER, ObjectID.WOODENSUPPORT1, ObjectID.PIRATECHESTOPEN, ObjectID.MILLTOP1,
		ObjectID.MILLTOP3, ObjectID.FAI_VARROCK_ROCKSLIDE_4);

	/** The config groups, in the order their constants are written. */
	enum Group
	{
		FURNITURE("CLASSIC_FURNITURE"),
		ACCESS("CLASSIC_ACCESS"),
		NATURE("CLASSIC_NATURE"),
		WALLS("CLASSIC_WALLS"),
		DECOR("CLASSIC_DECOR");

		final String setName;

		Group(String setName)
		{
			this.setName = setName;
		}
	}

	private static final String[] ACCESS_WORDS = {"ladder", "stair", "lever", "manhole", "rope", "lift", "hole",
		"cave entrance", "cart tunnel", "sewer pipe", "stronghold", "trapdoor", "secret door", "exit sign"};
	private static final String[] NATURE_WORDS = {"tree", "stump", "plant", "bush", "mushroom", "fern", "jungle",
		"waterlily", "leaves", "cabbage", "potato", "wheat", "onion", "thistle", "bullrush", "haystack",
		"log pile", "rockery", "rock", "ledge", "flower", "grass", "vine", "brick"};

	public static void main(String[] args) throws IOException
	{
		File febDir = new File(args.length > 0 ? args[0] : "retrocache/2005cache");
		File liveDir = RetroAssetGenerator.resolveLiveCacheDir();
		if (!febDir.isDirectory() || liveDir == null)
		{
			System.err.println("Needs the Feb-2005 cache at " + febDir.getAbsolutePath() + " and the live cache");
			System.exit(1);
			return;
		}

		String scenerySource = new String(Files.readAllBytes(SCENERY_SOURCE), StandardCharsets.UTF_8);
		Map<String, Integer> objectIds = GamevalNames.valuesByName(ObjectID.class);
		Map<Integer, String> objectNames = GamevalNames.namesByValue(ObjectID.class);
		Set<Integer> claimed = handWrittenIds(scenerySource, objectIds);
		claimed.addAll(LEFT_LIVE);

		List<Entry> entries = build(febDir, liveDir, claimed);
		writeScenery(scenerySource, entries, objectNames);
		writeMeshes(entries);

		int objects = entries.stream().mapToInt(e -> e.objectIds.size()).sum();
		System.out.println("Wrote " + entries.size() + " scenery entries covering " + objects + " live objects");
	}

	/** One generated constant: a 2005 mesh, how it is lit, coloured and turned, and the live ids it stands for. */
	static final class Entry
	{
		String name;
		int definition;
		int mesh;
		boolean liveCache;
		int ambient;
		int contrast;
		short[] find;
		short[] replace;
		int turn;
		boolean mirrored;
		String placement;
		Group group;
		ObjectDefinition primary;
		final List<Integer> objectIds = new ArrayList<>();
		String constant;
	}

	/**
	 * Ladders, stairs, manholes, trapdoors and holes are left as they are. Each is bound to a gap in the
	 * floor or a walking path that the live client draws and clips, and a stand-in drawn over it
	 * clashes with that - the planks of a ladder top showing through the floor around its hole.
	 */
	static boolean isFloorAccess(ObjectDefinition live)
	{
		String name = live == null || live.getName() == null ? "" : live.getName().toLowerCase(Locale.ROOT);
		return name.contains("ladder") || name.contains("stair") || name.contains("manhole")
			|| name.contains("trapdoor") || name.contains("trap door") || name.contains("hole");
	}

	static List<Entry> build(File febDir, File liveDir, Set<Integer> claimed) throws IOException
	{
		Map<Integer, RetroLocDefinition> feb = RetroLocDecoder.decodeDefinitions(febDir);
		RetroCacheReader retro = new RetroCacheReader(febDir);
		if (!retro.init())
		{
			throw new IOException("Could not read the Feb-2005 cache at " + febDir.getAbsolutePath());
		}

		Map<String, Entry> byKey = new LinkedHashMap<>();
		Set<Integer> taken = new HashSet<>(claimed);
		// Each live wall object's name, by id, for keepPairsWhole
		Map<Integer, String> liveNames = new HashMap<>();
		try (Store store = new Store(liveDir))
		{
			store.load();
			RetroTextureMap textures = RetroTextureMap.build(retro, store);
			ObjectManager objects = new ObjectManager(store);
			objects.load();
			for (ObjectDefinition object : objects.getObjects())
			{
				if (object.getName() != null && !"null".equals(object.getName()) && object.getObjectTypes() != null)
				{
					for (int type : object.getObjectTypes())
					{
						if (type == 0 || type == 9)
						{
							liveNames.put(object.getId(), object.getName().toLowerCase(Locale.ROOT));
							break;
						}
					}
				}
			}

			for (RetroLocDefinition def : new TreeMap<>(feb).values())
			{
				ObjectDefinition live = objects.getObject(def.getId());
				if (taken.contains(def.getId()) || isFloorAccess(live) || !isReproducible(def, live))
				{
					continue;
				}

				int[] febTypes = def.getModelTypes() == null ? new int[]{TYPE_CENTREPIECE} : def.getModelTypes();
				for (int index = 0; index < febTypes.length; index++)
				{
					int type = febTypes[index];
					String placement = placementOf(type);
					int liveModel = liveModelFor(live, type);
					if (placement == null || liveModel == -1 || index >= def.getModels().length)
					{
						continue;
					}

					int mesh = def.getModels()[index];
					ModelDefinition old = RetroRigVerifier.decodeRetroModel(retro, mesh);
					ModelDefinition liveMesh = load(store, liveModel);
					// A rigged 2005 mesh was animated by something the stand-in does not reproduce
					if (old == null || old.vertexCount == 0 || (old.getVertexGroups() != null && old.getVertexGroups().length > 0)
						|| liveMesh == null || liveMesh.vertexCount == 0)
					{
						continue;
					}

					// The definition's recolours, with the pairs that retexture - see texturedRecolours -
					// put in live texture ids. Null when one lands on a texture the live cache no longer
					// has, or the mesh keeps one: drawn flat, a fern's cutout leaves are solid green
					// panels, no closer to 2005 than the live plant
					short[][] recolours = texturedRecolours(def, old, textures);
					if (recolours == null)
					{
						continue;
					}

					boolean intactAtId = identical(old, load(store, mesh));
					if (!hasChanged(old, liveMesh) || (liveModel == mesh && intactAtId))
					{
						continue;
					}

					int turn = bestTurn(old, liveMesh, live);
					if (!looksDifferent(old, liveMesh, live, turn))
					{
						continue;
					}

					Entry entry = new Entry();
					entry.name = def.getName() == null || "null".equals(def.getName()) ? "Unnamed" : def.getName();
					entry.definition = def.getId();
					entry.mesh = mesh;
					entry.mirrored = live.isRotated();
					// A mirrored stand-in is drawn from the bundle, which is where the mirroring happens
					entry.liveCache = intactAtId && !entry.mirrored;
					entry.ambient = def.getAmbient();
					entry.contrast = def.getContrast();
					entry.find = recolours[0];
					entry.replace = recolours[1];
					entry.turn = turn;
					entry.placement = placement;
					entry.group = groupOf(entry.name, placement);
					entry.primary = live;

					String key = placement + "|" + entry.mirrored + "|" + mesh + "|" + entry.ambient + "|" + entry.contrast + "|" + Arrays.toString(entry.find)
						+ "|" + Arrays.toString(entry.replace) + "|" + entry.turn + "|" + live.getSizeX() + "x" + live.getSizeY()
						+ "|" + entry.name.toLowerCase(Locale.ROOT);
					Entry existing = byKey.putIfAbsent(key, entry);
					(existing != null ? existing : entry).objectIds.add(def.getId());
				}
				taken.add(def.getId());
			}

			// The untinted live copies, which 2005 never had, follow the entry their live twin takes
			for (ObjectDefinition live : objects.getObjects())
			{
				// Unnamed copies are left alone: with no name, a shared model says too little about the object
				if (taken.contains(live.getId()) || live.getName() == null || "null".equals(live.getName()))
				{
					continue;
				}
				RetroLocDefinition namesake = feb.get(live.getId());
				if (namesake != null && live.getName().equalsIgnoreCase(namesake.getName()))
				{
					continue;
				}
				// A copy joins every entry its twin is in, mirrored or not as the copy itself is drawn -
				// the other leaf of a double door is the same model mirrored
				ObjectDefinition twin = null;
				for (Entry entry : byKey.values())
				{
					if (twin == null && entry.primary != null && isCopy(live, entry.primary))
					{
						twin = entry.primary;
					}
				}
				if (twin != null)
				{
					List<Entry> twins = new ArrayList<>();
					for (Entry entry : byKey.values())
					{
						if (entry.primary == twin)
						{
							twins.add(entry);
						}
					}
					for (Entry entry : twins)
					{
						entry(byKey, entry, live.isRotated()).objectIds.add(live.getId());
					}
					taken.add(live.getId());
				}
			}
		}
		finally
		{
			retro.close();
		}

		keepPairsWhole(byKey.values(), liveNames);

		List<Entry> entries = new ArrayList<>(byKey.values());
		entries.removeIf(e -> e.objectIds.isEmpty());
		entries.sort(Comparator.comparing((Entry e) -> e.group)
			.thenComparing(e -> e.name.toLowerCase(Locale.ROOT))
			.thenComparingInt(e -> e.mesh)
			.thenComparingInt(e -> e.definition));
		Map<String, Integer> used = new HashMap<>();
		for (Entry entry : entries)
		{
			entry.objectIds.sort(Integer::compare);
			String base = "CLASSIC_" + entry.name.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_")
				.replaceAll("^_|_$", "") + "_" + entry.mesh
				+ ("GAME_OBJECT".equals(entry.placement) ? "" : "_" + entry.placement);
			int seen = used.merge(base, 1, Integer::sum);
			entry.constant = seen == 1 ? base : base + "_" + seen;
		}
		return entries;
	}

	/**
	 * A definition's recolour pairs as the stand-in applies them, or null when the 2005 look cannot
	 * be drawn. The 2005 client kept a textured face's texture id in its colour, so a pair whose
	 * colour to find is a texture the mesh uses retextured it - the 2005 door model is rock, texture
	 * 2, and the door recolours 2 to 0, the wooden door. Such a pair is put in live texture ids. Null
	 * when, after the pairs, a face would be drawn with a texture the live cache no longer has.
	 */
	static short[][] texturedRecolours(RetroLocDefinition def, ModelDefinition mesh, RetroTextureMap textures)
	{
		short[] find = def.getOriginalColors() == null ? new short[0] : def.getOriginalColors().clone();
		short[] replace = def.getReplacementColors() == null ? new short[0] : def.getReplacementColors().clone();

		Set<Integer> used = new HashSet<>();
		if (mesh.faceTextures != null)
		{
			for (short texture : mesh.faceTextures)
			{
				if (texture >= 0)
				{
					used.add((int) texture);
				}
			}
		}

		Set<Integer> drawn = new HashSet<>(used);
		for (int pair = 0; pair < find.length && pair < replace.length; pair++)
		{
			if (!used.contains((int) find[pair]))
			{
				continue;
			}
			drawn.remove((int) find[pair]);
			drawn.add((int) replace[pair]);
			int liveFind = textures.liveTexture(find[pair]);
			int liveReplace = textures.liveTexture(replace[pair]);
			if (liveFind < 0 || liveReplace < 0)
			{
				return null;
			}
			find[pair] = (short) liveFind;
			replace[pair] = (short) liveReplace;
		}

		for (int texture : drawn)
		{
			if (textures.liveTexture(texture) < 0)
			{
				return null;
			}
		}
		return new short[][]{find, replace};
	}

	/**
	 * Drops every door or gate leaf whose other leaf stays live. The two leaves of a double door or
	 * gate are often two objects of their own, with ids next to each other and models of their own,
	 * and a pair drawn half 2005 and half live looks broken; whole or not at all. A leaf's partner is
	 * a named wall object within two ids of it, of the same name, and restored as the same kind of
	 * wall. Repeated until nothing more drops, as one dropped leaf can leave another alone.
	 */
	static void keepPairsWhole(java.util.Collection<Entry> entries, Map<Integer, String> liveNames)
	{
		boolean dropped = true;
		while (dropped)
		{
			dropped = false;
			Map<String, Set<Integer>> restored = new HashMap<>();
			for (Entry entry : entries)
			{
				restored.computeIfAbsent(entry.placement, k -> new HashSet<>()).addAll(entry.objectIds);
			}

			for (Entry entry : entries)
			{
				if (!entry.placement.endsWith("WALL"))
				{
					continue;
				}
				Set<Integer> same = restored.get(entry.placement);
				for (java.util.Iterator<Integer> ids = entry.objectIds.iterator(); ids.hasNext(); )
				{
					int id = ids.next();
					String name = liveNames.get(id);
					if (name == null)
					{
						continue;
					}
					for (int partner = id - 2; partner <= id + 2; partner++)
					{
						if (partner != id && name.equals(liveNames.get(partner)) && !same.contains(partner))
						{
							ids.remove();
							dropped = true;
							break;
						}
					}
				}
			}
		}
	}

	/** The entry a twin's copy belongs in: the twin's own, or its mirrored counterpart, made as needed. */
	private static Entry entry(Map<String, Entry> byKey, Entry twin, boolean mirrored)
	{
		if (twin.mirrored == mirrored)
		{
			return twin;
		}
		String key = "copy|" + mirrored + "|" + twin.placement + "|" + twin.definition + "|" + twin.mesh;
		return byKey.computeIfAbsent(key, k ->
		{
			Entry copy = new Entry();
			copy.name = twin.name;
			copy.definition = twin.definition;
			copy.mesh = twin.mesh;
			copy.liveCache = !mirrored && twin.liveCache;
			copy.ambient = twin.ambient;
			copy.contrast = twin.contrast;
			copy.find = twin.find;
			copy.replace = twin.replace;
			copy.turn = twin.turn;
			copy.mirrored = mirrored;
			copy.placement = twin.placement;
			copy.group = twin.group;
			copy.primary = null;
			return copy;
		});
	}

	/** One centrepiece model, the same footprint, nothing the stand-in leaves out, and no switching live. */
	static boolean isReproducible(RetroLocDefinition def, ObjectDefinition live)
	{
		// With no placement types, a definition's models are merged into one centrepiece; only one is kept
		if (def.getModels() == null || (def.getModelTypes() == null && def.getModels().length != 1))
		{
			return false;
		}
		if (def.getAnimation() != -1 || def.getScaleX() != 128 || def.getScaleY() != 128 || def.getScaleZ() != 128
			|| def.getOffsetX() != 0 || def.getOffsetY() != 0 || def.getOffsetZ() != 0
			|| def.isContouredGround() || def.getChildren() != null || def.getVarbit() != -1 || def.getVarp() != -1)
		{
			return false;
		}
		if (live == null || !String.valueOf(live.getName()).equalsIgnoreCase(String.valueOf(def.getName())))
		{
			return false;
		}
		// Mirrored in both, or in neither: the stand-in mirrors as the live object does
		return isPlainLive(live) && live.isRotated() == def.isMirrored()
			&& live.getSizeX() == def.getSizeX() && live.getSizeY() == def.getSizeY();
	}

	private static boolean isPlainLive(ObjectDefinition live)
	{
		int[] models = live.getObjectModels();
		int[] types = live.getObjectTypes();
		return models != null && (types != null || models.length == 1)
			&& live.getConfigChangeDest() == null && live.getVarbitID() == -1 && live.getVarpID() == -1;
	}

	/**
	 * The RetroScenery placement a 2005 model of a placement type is restored as, or null for one
	 * the stand-ins cannot reproduce - the wall corners, types 1 to 3, and the roofs. Types 4 to 8
	 * share the wall decoration model, filed under 4; 11 shares the centrepiece's, under 10.
	 */
	static String placementOf(int type)
	{
		switch (type)
		{
			case 0:
				return "WALL";
			case 4:
				return "WALL_DECORATION";
			case 9:
				return "DIAGONAL_WALL";
			case TYPE_CENTREPIECE:
				return "GAME_OBJECT";
			case 22:
				return "GROUND_DECORATION";
			default:
				return null;
		}
	}

	/** The live object's model for a placement type, or -1 when it has none or several merged. */
	static int liveModelFor(ObjectDefinition live, int type)
	{
		int[] models = live.getObjectModels();
		int[] types = live.getObjectTypes();
		if (types == null)
		{
			return type == TYPE_CENTREPIECE && models.length == 1 ? models[0] : -1;
		}
		for (int i = 0; i < types.length; i++)
		{
			if (types[i] == type && i < models.length)
			{
				return models[i];
			}
		}
		return -1;
	}

	static boolean isCopy(ObjectDefinition live, ObjectDefinition twin)
	{
		return isPlainLive(live) && String.valueOf(live.getName()).equalsIgnoreCase(String.valueOf(twin.getName()))
			&& Arrays.equals(live.getObjectModels(), twin.getObjectModels())
			&& Arrays.equals(live.getObjectTypes(), twin.getObjectTypes())
			&& Arrays.equals(live.getRecolorToFind(), twin.getRecolorToFind())
			&& Arrays.equals(live.getRecolorToReplace(), twin.getRecolorToReplace())
			&& Arrays.equals(live.getRetextureToFind(), twin.getRetextureToFind())
			&& live.getModelSizeX() == twin.getModelSizeX() && live.getModelSizeY() == twin.getModelSizeY()
			&& live.getModelSizeHeight() == twin.getModelSizeHeight()
			&& live.getSizeX() == twin.getSizeX() && live.getSizeY() == twin.getSizeY();
	}

	/** The vertex counts differ by more than a tenth, or fewer than 60% of the 2005 positions survive. */
	static boolean hasChanged(ModelDefinition old, ModelDefinition live)
	{
		int slack = Math.max(2, old.vertexCount / 10);
		return Math.abs(old.vertexCount - live.vertexCount) > slack || overlapPercent(old, live) < 60;
	}

	/**
	 * Whether the 2005 mesh would look different in game, not just differ in its data. Many live
	 * meshes are the 2005 one re-exported - a vertex split, a point nudged - and a stand-in for one
	 * of those costs a draw and shows nothing. Different means any of:
	 * <ul>
	 *   <li>the shapes stand apart: the mean distance from each mesh's vertices to the other's
	 *       nearest, both ways, is at least 7% of the larger mesh's diagonal;</li>
	 *   <li>under 70% of the 2005 faces keep a colour the live mesh still uses;</li>
	 *   <li>the share of textured faces moved by more than a fifth - a textured 2005 door;</li>
	 *   <li>one mesh has at least twice the vertices of the other - a flat panel rebuilt in detail.</li>
	 * </ul>
	 * The thresholds were set by drawing every candidate beside its live mesh and checking where
	 * "the same object" ended.
	 */
	static boolean looksDifferent(ModelDefinition old, ModelDefinition live, ObjectDefinition def, int turn)
	{
		return looksDifferent(old, live, def.getModelSizeX(), def.getModelSizeHeight(), def.getModelSizeY(), turn);
	}

	/** {@link #looksDifferent} for a live mesh drawn at the given scale, 128 for none. */
	static boolean looksDifferent(ModelDefinition old, ModelDefinition live, int scaleX, int scaleY, int scaleZ, int turn)
	{
		int few = Math.min(old.vertexCount, live.vertexCount);
		int many = Math.max(old.vertexCount, live.vertexCount);
		if (many >= few * 2)
		{
			return true;
		}
		if (Math.abs(texturedShare(old) - texturedShare(live)) > 0.2)
		{
			return true;
		}

		Set<Long> liveColours = new HashSet<>();
		for (int face = 0; face < live.faceCount; face++)
		{
			liveColours.add(colourKey(live, face));
		}
		int kept = 0;
		for (int face = 0; face < old.faceCount; face++)
		{
			kept += liveColours.contains(colourKey(old, face)) ? 1 : 0;
		}
		if (old.faceCount > 0 && kept < old.faceCount * 0.7)
		{
			return true;
		}

		float[][] a = positions(old, turn, 128, 128, 128);
		float[][] b = positions(live, 0, scaleX, scaleY, scaleZ);
		double diagonal = Math.max(Math.max(diagonal(a), diagonal(b)), 1);
		double apart = (meanNearest(a, b) + meanNearest(b, a)) / 2;
		return apart / diagonal >= 0.07;
	}

	private static double texturedShare(ModelDefinition mesh)
	{
		if (mesh.faceCount == 0)
		{
			return 0;
		}
		int textured = 0;
		for (int face = 0; face < mesh.faceCount; face++)
		{
			textured += isTextured(mesh, face) ? 1 : 0;
		}
		return textured / (double) mesh.faceCount;
	}

	private static boolean isTextured(ModelDefinition mesh, int face)
	{
		return (mesh.faceTextures != null && mesh.faceTextures[face] >= 0)
			|| (mesh.faceRenderTypes != null && (mesh.faceRenderTypes[face] & 3) >= 2);
	}

	private static long colourKey(ModelDefinition mesh, int face)
	{
		return (mesh.faceColors[face] & 0xFFFFL) << 1 | (isTextured(mesh, face) ? 1 : 0);
	}

	/** The mesh's vertices, at the given scale and turned as ObjectPlacement.turn turns them. */
	private static float[][] positions(ModelDefinition mesh, int turn, int scaleX, int scaleY, int scaleZ)
	{
		float[][] out = new float[mesh.vertexCount][];
		for (int v = 0; v < mesh.vertexCount; v++)
		{
			float x = mesh.vertexX[v] * scaleX / 128f;
			float y = mesh.vertexY[v] * scaleY / 128f;
			float z = mesh.vertexZ[v] * scaleZ / 128f;
			float tx = turn == 1 ? z : turn == 2 ? -x : turn == 3 ? -z : x;
			float tz = turn == 1 ? -x : turn == 2 ? -z : turn == 3 ? x : z;
			out[v] = new float[]{tx, y, tz};
		}
		return out;
	}

	private static double diagonal(float[][] points)
	{
		float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
		float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
		for (float[] p : points)
		{
			for (int k = 0; k < 3; k++)
			{
				min[k] = Math.min(min[k], p[k]);
				max[k] = Math.max(max[k], p[k]);
			}
		}
		double dx = max[0] - min[0];
		double dy = max[1] - min[1];
		double dz = max[2] - min[2];
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	private static double meanNearest(float[][] from, float[][] to)
	{
		double total = 0;
		for (float[] p : from)
		{
			double best = Double.MAX_VALUE;
			for (float[] q : to)
			{
				double dx = p[0] - q[0];
				double dy = p[1] - q[1];
				double dz = p[2] - q[2];
				best = Math.min(best, dx * dx + dy * dy + dz * dz);
			}
			total += Math.sqrt(best);
		}
		return from.length == 0 ? 0 : total / from.length;
	}

	static int overlapPercent(ModelDefinition old, ModelDefinition live)
	{
		Map<String, Integer> remaining = new HashMap<>();
		for (int i = 0; i < live.vertexCount; i++)
		{
			remaining.merge(live.vertexX[i] + "," + live.vertexY[i] + "," + live.vertexZ[i], 1, Integer::sum);
		}
		int shared = 0;
		for (int i = 0; i < old.vertexCount; i++)
		{
			String key = old.vertexX[i] + "," + old.vertexY[i] + "," + old.vertexZ[i];
			Integer left = remaining.get(key);
			if (left != null && left > 0)
			{
				remaining.put(key, left - 1);
				shared++;
			}
		}
		return shared * 100 / old.vertexCount;
	}

	/**
	 * The quarter turn, as ObjectPlacement.turn applies it, that lays the 2005 mesh over the live one.
	 * Rebuilt meshes kept the convention of the mesh they replaced, so a turn is only taken on hard
	 * evidence: at least 40% of the turned 2005 vertices land exactly on live ones, at the live scale,
	 * and 25 points more than land unturned. Without it the object stays as placed.
	 */
	static int bestTurn(ModelDefinition old, ModelDefinition live, ObjectDefinition def)
	{
		Map<String, Integer> livePositions = new HashMap<>();
		for (int j = 0; j < live.vertexCount; j++)
		{
			int x = Math.round(live.vertexX[j] * def.getModelSizeX() / 128f);
			int y = Math.round(live.vertexY[j] * def.getModelSizeHeight() / 128f);
			int z = Math.round(live.vertexZ[j] * def.getModelSizeY() / 128f);
			livePositions.merge(x + "," + y + "," + z, 1, Integer::sum);
		}

		int[] shared = new int[4];
		for (int turn = 0; turn < 4; turn++)
		{
			Map<String, Integer> remaining = new HashMap<>(livePositions);
			for (int i = 0; i < old.vertexCount; i++)
			{
				int x = old.vertexX[i];
				int z = old.vertexZ[i];
				int tx = turn == 1 ? z : turn == 2 ? -x : turn == 3 ? -z : x;
				int tz = turn == 1 ? -x : turn == 2 ? -z : turn == 3 ? x : z;
				String key = tx + "," + old.vertexY[i] + "," + tz;
				Integer left = remaining.get(key);
				if (left != null && left > 0)
				{
					remaining.put(key, left - 1);
					shared[turn]++;
				}
			}
		}

		int best = 0;
		for (int turn = 1; turn < 4; turn++)
		{
			if (shared[turn] > shared[best])
			{
				best = turn;
			}
		}
		int bestPercent = shared[best] * 100 / old.vertexCount;
		int nonePercent = shared[0] * 100 / old.vertexCount;
		return best != 0 && bestPercent >= 40 && bestPercent >= nonePercent + 25 ? best : 0;
	}

	static Group groupOf(String name, String placement)
	{
		if ("WALL".equals(placement) || "DIAGONAL_WALL".equals(placement))
		{
			return Group.WALLS;
		}
		if ("WALL_DECORATION".equals(placement) || "GROUND_DECORATION".equals(placement))
		{
			return Group.DECOR;
		}
		String lower = name.toLowerCase(Locale.ROOT);
		for (String word : ACCESS_WORDS)
		{
			if (lower.contains(word))
			{
				return Group.ACCESS;
			}
		}
		for (String word : NATURE_WORDS)
		{
			if (lower.contains(word))
			{
				return Group.NATURE;
			}
		}
		return Group.FURNITURE;
	}

	/** The live ids the hand-written constants, above the generated block, already claim. */
	static Set<Integer> handWrittenIds(String source, Map<String, Integer> objectIds)
	{
		int begin = source.indexOf(BEGIN);
		String handWritten = begin < 0 ? source : source.substring(0, begin);
		Set<Integer> ids = new HashSet<>();
		Matcher matcher = Pattern.compile("ObjectID\\.([A-Z0-9_]+)").matcher(handWritten);
		while (matcher.find())
		{
			Integer id = objectIds.get(matcher.group(1));
			if (id != null)
			{
				ids.add(id);
			}
		}
		return ids;
	}

	static void writeScenery(String source, List<Entry> entries, Map<Integer, String> objectNames) throws IOException
	{
		StringBuilder constants = new StringBuilder(BEGIN).append('\n');
		for (int i = 0; i < entries.size(); i++)
		{
			Entry e = entries.get(i);
			constants.append("\t/** 2005 def ").append(e.definition).append(" \"").append(e.name.replace("*/", ""))
				.append("\", mesh ").append(e.mesh).append(e.liveCache ? ", intact in the live cache" : "")
				.append(". */\n");
			constants.append('\t').append(e.constant).append("(Source.").append(e.liveCache ? "LIVE_CACHE" : "BUNDLE")
				.append(", Placement.").append(e.placement).append(", new int[]{").append(e.mesh).append("}, ")
				.append(e.ambient).append(", ").append(e.contrast).append(", -1, Turn.")
				.append(new String[]{"NONE", "QUARTER", "HALF", "THREE_QUARTERS"}[e.turn])
				.append(e.mirrored ? ", Mirror.MIRRORED" : "")
				.append(",\n\t\t").append(shorts(e.find)).append(", ").append(shorts(e.replace));
			List<String> lines = new ArrayList<>();
			StringBuilder line = new StringBuilder();
			for (int id : e.objectIds)
			{
				String name = objectNames.get(id);
				String token = name != null ? "ObjectID." + name : String.valueOf(id);
				if (line.length() > 0 && line.length() + token.length() + 2 > 90)
				{
					lines.add(line.toString());
					line.setLength(0);
				}
				line.append(line.length() > 0 ? ", " : "").append(token);
			}
			lines.add(line.toString());
			for (String ids : lines)
			{
				constants.append(",\n\t\t").append(ids);
			}
			constants.append(i + 1 < entries.size() ? "),\n\n" : ");\n");
		}
		constants.append('\t').append(END);

		StringBuilder sets = new StringBuilder(SETS_BEGIN).append('\n');
		for (Group group : Group.values())
		{
			Entry first = null;
			Entry last = null;
			for (Entry e : entries)
			{
				if (e.group == group)
				{
					first = first == null ? e : first;
					last = e;
				}
			}
			sets.append("\t/** The generated ").append(group.name().toLowerCase(Locale.ROOT)).append(" scenery. */\n");
			sets.append("\tstatic final Set<RetroScenery> ").append(group.setName).append(" = ")
				.append(first == null ? "EnumSet.noneOf(RetroScenery.class)"
					: "Collections.unmodifiableSet(EnumSet.range(" + first.constant + ", " + last.constant + "))")
				.append(";\n\n");
		}
		sets.append('\t').append(SETS_END);

		String updated = replaceBetween(source, BEGIN, END, constants.toString());
		updated = replaceBetween(updated, SETS_BEGIN, SETS_END, sets.toString());
		Files.write(SCENERY_SOURCE, updated.getBytes(StandardCharsets.UTF_8));
	}

	static void writeMeshes(List<Entry> entries) throws IOException
	{
		int[] meshes = entries.stream().filter(e -> !e.liveCache).mapToInt(e -> e.mesh).distinct().sorted().toArray();
		StringBuilder block = new StringBuilder(MESHES_BEGIN).append('\n');
		block.append("\tstatic final int[] CLASSIC_SCENERY_MESHES = {\n");
		StringBuilder line = new StringBuilder("\t\t");
		for (int i = 0; i < meshes.length; i++)
		{
			String token = meshes[i] + (i + 1 < meshes.length ? ", " : "");
			if (line.length() + token.length() > 100)
			{
				block.append(line.toString().replaceAll("\\s+$", "")).append('\n');
				line = new StringBuilder("\t\t");
			}
			line.append(token);
		}
		block.append(line).append("};\n\t").append(MESHES_END);

		String source = new String(Files.readAllBytes(ASSET_GENERATOR_SOURCE), StandardCharsets.UTF_8);
		Files.write(ASSET_GENERATOR_SOURCE, replaceBetween(source, MESHES_BEGIN, MESHES_END, block.toString())
			.getBytes(StandardCharsets.UTF_8));
	}

	private static String replaceBetween(String source, String begin, String end, String block)
	{
		int from = source.indexOf(begin);
		int to = source.indexOf(end);
		if (from < 0 || to < from)
		{
			throw new IllegalStateException("Missing " + begin + " ... " + end + " markers");
		}
		return source.substring(0, from) + block + source.substring(to + end.length());
	}

	private static String shorts(short[] values)
	{
		StringBuilder out = new StringBuilder("new short[]{");
		for (int i = 0; i < values.length; i++)
		{
			out.append(i > 0 ? ", " : "").append(values[i]);
		}
		return out.append('}').toString();
	}

	private static ModelDefinition load(Store store, int modelId)
	{
		try
		{
			Archive archive = store.getIndex(IndexType.MODELS).getArchive(modelId);
			return archive == null ? null
				: new ModelLoader().load(modelId, archive.decompress(store.getStorage().loadArchive(archive)));
		}
		catch (IOException | RuntimeException e)
		{
			return null;
		}
	}

	static boolean identical(ModelDefinition a, ModelDefinition b)
	{
		return a != null && b != null && a.vertexCount == b.vertexCount && a.faceCount == b.faceCount
			&& Arrays.equals(a.vertexX, b.vertexX) && Arrays.equals(a.vertexY, b.vertexY)
			&& Arrays.equals(a.vertexZ, b.vertexZ) && Arrays.equals(a.faceIndices1, b.faceIndices1)
			&& Arrays.equals(a.faceIndices2, b.faceIndices2) && Arrays.equals(a.faceIndices3, b.faceIndices3)
			&& Arrays.equals(a.faceColors, b.faceColors);
	}
}
