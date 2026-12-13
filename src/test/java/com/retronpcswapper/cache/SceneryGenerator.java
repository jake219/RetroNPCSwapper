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
 * {@link RetroAssetGenerator} bundles for it: every Feb-2005 scenery object whose live object, at
 * the same id and of the same name, is now drawn from a different mesh.
 *
 * <p>Kept to the objects a stand-in reproduces faithfully: one model placed as a centrepiece in
 * both caches, the same footprint, no scale, offset, mirroring or animation in 2005, and no
 * varbit or varp switching it live - a switching object is known by its placed id, not the child
 * the client draws. "Changed" means the vertex counts differ by more than a tenth or fewer than
 * 60% of the 2005 positions survive; a touched-up mesh is left live. The quarter turn is whichever
 * best lays the 2005 mesh over the live one, and only taken when it is clearly better than none.
 *
 * <p>Untinted live copies - another id of the same name, models, recolours, scale and footprint,
 * with no 2005 namesake of its own - follow, as the hand-written entries' copies do. Objects the
 * hand-written entries above the generated block already claim are left to them.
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
	 */
	private static final Set<Integer> LEFT_LIVE = Set.of(ObjectID.OAKTREE_STUMP, ObjectID.MAGIC_TREE_STUMP,
		ObjectID.TROLL_STRONGHOLD_DOOR, ObjectID.TUNNELSTAIRS, ObjectID.TUNNELSTAIRSTOP, ObjectID.PUZZLE_LADDER_TOP,
		ObjectID.ELEMENTAL_WORKSHOP_SPIRALSTAIRSTOP, ObjectID.HAUNTEDFOUNTAIN, ObjectID.STATUE_BASE,
		ObjectID.MANHOLEOPEN, ObjectID.WATCHLEVERUP);

	/** The config groups, in the order their constants are written. */
	enum Group
	{
		FURNITURE("CLASSIC_FURNITURE"),
		ACCESS("CLASSIC_ACCESS"),
		NATURE("CLASSIC_NATURE");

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
		Group group;
		ObjectDefinition primary;
		final List<Integer> objectIds = new ArrayList<>();
		String constant;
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
		try (Store store = new Store(liveDir))
		{
			store.load();
			ObjectManager objects = new ObjectManager(store);
			objects.load();

			for (RetroLocDefinition def : new TreeMap<>(feb).values())
			{
				ObjectDefinition live = objects.getObject(def.getId());
				if (taken.contains(def.getId()) || !isReproducible(def, live))
				{
					continue;
				}

				int mesh = def.getModels()[0];
				ModelDefinition old = RetroRigVerifier.decodeRetroModel(retro, mesh);
				ModelDefinition liveMesh = load(store, live.getObjectModels()[0]);
				// A rigged 2005 mesh was animated by something the stand-in does not reproduce
				if (old == null || old.vertexCount == 0 || (old.getVertexGroups() != null && old.getVertexGroups().length > 0)
					|| liveMesh == null || liveMesh.vertexCount == 0)
				{
					continue;
				}

				boolean intactAtId = identical(old, load(store, mesh));
				if (!hasChanged(old, liveMesh) || (live.getObjectModels()[0] == mesh && intactAtId))
				{
					continue;
				}

				Entry entry = new Entry();
				entry.name = def.getName();
				entry.definition = def.getId();
				entry.mesh = mesh;
				entry.liveCache = intactAtId;
				entry.ambient = def.getAmbient();
				entry.contrast = def.getContrast();
				entry.find = def.getOriginalColors() == null ? new short[0] : def.getOriginalColors();
				entry.replace = def.getReplacementColors() == null ? new short[0] : def.getReplacementColors();
				entry.turn = bestTurn(old, liveMesh, live);
				entry.group = groupOf(def.getName());
				entry.primary = live;

				String key = mesh + "|" + entry.ambient + "|" + entry.contrast + "|" + Arrays.toString(entry.find)
					+ "|" + Arrays.toString(entry.replace) + "|" + entry.turn + "|" + live.getSizeX() + "x" + live.getSizeY()
					+ "|" + entry.name.toLowerCase(Locale.ROOT);
				Entry existing = byKey.putIfAbsent(key, entry);
				(existing != null ? existing : entry).objectIds.add(def.getId());
				taken.add(def.getId());
			}

			// The untinted live copies, which 2005 never had, follow the entry their live twin takes
			for (ObjectDefinition live : objects.getObjects())
			{
				if (taken.contains(live.getId()) || live.getName() == null)
				{
					continue;
				}
				RetroLocDefinition namesake = feb.get(live.getId());
				if (namesake != null && live.getName().equalsIgnoreCase(namesake.getName()))
				{
					continue;
				}
				for (Entry entry : byKey.values())
				{
					if (isCopy(live, entry.primary))
					{
						entry.objectIds.add(live.getId());
						taken.add(live.getId());
						break;
					}
				}
			}
		}
		finally
		{
			retro.close();
		}

		List<Entry> entries = new ArrayList<>(byKey.values());
		entries.sort(Comparator.comparing((Entry e) -> e.group)
			.thenComparing(e -> e.name.toLowerCase(Locale.ROOT))
			.thenComparingInt(e -> e.mesh)
			.thenComparingInt(e -> e.definition));
		Map<String, Integer> used = new HashMap<>();
		for (Entry entry : entries)
		{
			entry.objectIds.sort(Integer::compare);
			String base = "CLASSIC_" + entry.name.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_")
				.replaceAll("^_|_$", "") + "_" + entry.mesh;
			int seen = used.merge(base, 1, Integer::sum);
			entry.constant = seen == 1 ? base : base + "_" + seen;
		}
		return entries;
	}

	/** One centrepiece model, the same footprint, nothing the stand-in leaves out, and no switching live. */
	static boolean isReproducible(RetroLocDefinition def, ObjectDefinition live)
	{
		if (def.getName() == null || "null".equals(def.getName()) || def.getModels() == null || def.getModels().length != 1
			|| (def.getModelTypes() != null && !(def.getModelTypes().length == 1 && def.getModelTypes()[0] == TYPE_CENTREPIECE)))
		{
			return false;
		}
		if (def.getAnimation() != -1 || def.getScaleX() != 128 || def.getScaleY() != 128 || def.getScaleZ() != 128
			|| def.getOffsetX() != 0 || def.getOffsetY() != 0 || def.getOffsetZ() != 0 || def.isMirrored()
			|| def.getChildren() != null || def.getVarbit() != -1 || def.getVarp() != -1)
		{
			return false;
		}
		if (live == null || live.getName() == null || !live.getName().equalsIgnoreCase(def.getName()))
		{
			return false;
		}
		return isPlainLive(live) && live.getSizeX() == def.getSizeX() && live.getSizeY() == def.getSizeY();
	}

	private static boolean isPlainLive(ObjectDefinition live)
	{
		int[] models = live.getObjectModels();
		int[] types = live.getObjectTypes();
		return models != null && models.length == 1
			&& (types == null || (types.length == 1 && types[0] == TYPE_CENTREPIECE))
			&& live.getConfigChangeDest() == null && live.getVarbitID() == -1 && live.getVarpID() == -1
			&& !live.isRotated();
	}

	static boolean isCopy(ObjectDefinition live, ObjectDefinition twin)
	{
		return isPlainLive(live) && live.getName().equalsIgnoreCase(twin.getName())
			&& Arrays.equals(live.getObjectModels(), twin.getObjectModels())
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

	static Group groupOf(String name)
	{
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
				.append(", Placement.GAME_OBJECT, new int[]{").append(e.mesh).append("}, ")
				.append(e.ambient).append(", ").append(e.contrast).append(", -1, Turn.")
				.append(new String[]{"NONE", "QUARTER", "HALF", "THREE_QUARTERS"}[e.turn])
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
