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

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.retronpcswapper.RetroHumanEntry;
import com.retronpcswapper.RetroNpcMapping;
import com.retronpcswapper.RetroNpcMappingEntry;
import com.retronpcswapper.RetroNpcSwapperPlugin;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.runelite.cache.NpcManager;
import net.runelite.cache.definitions.NpcDefinition;
import net.runelite.cache.fs.Store;

/**
 * Dev-only tool that writes retro-humans.json: every live human that is still a Feb-2005 human
 * definition of the same name, drawn as that definition part for part.
 *
 * <p>A live human is matched to the Feb-2005 definition of its name that shares the most of its
 * recolor pairs, then the most of its parts, then the lowest id. It is kept when that match is
 * certain - the 2005 definition's every recolor pair is still on it, or with no pairs to go on, all
 * but two of its parts are - or when its name has only the one 2005 definition, or when it is one of
 * the {@link #CITIZENS}, whose every variant was a plain townsperson. A guard, banker or pirate that
 * matches nothing is a later design wearing an old name, and stays modern.
 *
 * <p>Run with {@code ./gradlew generateHumanMappings}, from the repo root, with the Feb-2005 cache in
 * {@code retrocache/2005cache} and the live cache where {@link RetroAssetGenerator} looks for it.
 * Lives in the test sourceSet and never ships.
 */
public class HumanMappingGenerator
{
	static final Path OUTPUT_PATH = Paths.get("src/main/resources/com/retronpcswapper/retro-humans.json");

	/** The pose and walk sequences only a human plays. */
	private static final Set<Integer> HUMAN_POSES = Set.of(808, 813, 819, 1146);

	/** Townsfolk with many 2005 variants, any of which is right for a live one that matches none. */
	private static final Set<String> CITIZENS = Set.of(
		"man", "woman", "farmer", "thief", "bartender", "shop keeper", "shop assistant", "monk", "priest",
		"wizard", "druid", "cook");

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

		List<RetroHumanEntry> entries = build(febDir, liveDir);
		Files.createDirectories(OUTPUT_PATH.getParent());
		Gson gson = new Gson();
		try (Writer out = Files.newBufferedWriter(OUTPUT_PATH, StandardCharsets.UTF_8))
		{
			// One definition a line keeps the diff of a regeneration readable
			out.write("[\n");
			for (int i = 0; i < entries.size(); i++)
			{
				out.write(gson.toJson(entries.get(i)));
				out.write(i + 1 < entries.size() ? ",\n" : "\n");
			}
			out.write("]\n");
		}

		int ids = entries.stream().mapToInt(e -> e.getNpcIds().length).sum();
		System.out.println("Wrote " + entries.size() + " definitions covering " + ids + " live NPCs to " + OUTPUT_PATH);
	}

	static List<RetroHumanEntry> build(File febDir, File liveDir) throws IOException
	{
		loadHandBuiltMappings();

		Map<String, List<RetroNpcDefinition>> febByName = new HashMap<>();
		for (RetroNpcDefinition def : new TreeMap<>(NpcMappingGenerator.decodeDefinitions(febDir)).values())
		{
			if (def.getName() != null && def.getModels() != null && def.getModels().length > 1
				&& def.getWalkAnimation() == 819)
			{
				febByName.computeIfAbsent(key(def.getName()), k -> new ArrayList<>()).add(def);
			}
		}

		Map<RetroNpcDefinition, List<Integer>> chosen = new LinkedHashMap<>();
		try (Store store = new Store(liveDir))
		{
			store.load();
			NpcManager npcs = new NpcManager(store);
			npcs.load();
			for (NpcDefinition live : npcs.getNpcs())
			{
				if (live.name == null || live.models == null || live.models.length < 2
					|| !(HUMAN_POSES.contains(live.standingAnimation) || HUMAN_POSES.contains(live.walkingAnimation)))
				{
					continue;
				}

				List<RetroNpcDefinition> candidates = febByName.get(key(live.name));
				if (candidates == null || RetroNpcMapping.isExcluded(live.id) || RetroNpcMapping.get(live.id, live.name) != null)
				{
					continue;
				}

				RetroNpcDefinition match = bestMatch(live, candidates);
				// A 2005 definition that stood in some other pose (a dancer, a sleeper, a captive)
				// was a scene of its own; only the plain townsfolk stance and walk are bundled
				if (match != null && (!HUMAN_POSES.contains(match.getStanceAnimation()) || match.getWalkAnimation() != 819))
				{
					continue;
				}
				if (match != null && (isCertain(live, match) || candidates.size() == 1
					|| CITIZENS.contains(key(live.name))))
				{
					chosen.computeIfAbsent(match, k -> new ArrayList<>()).add(live.id);
				}
			}
		}

		// A part the Feb-2005 cache holds only truncated cannot be bundled, so its wearers stay modern
		RetroCacheReader retro = new RetroCacheReader(febDir);
		if (!retro.init())
		{
			throw new IOException("Could not read the Feb-2005 cache at " + febDir.getAbsolutePath());
		}
		Map<RetroNpcDefinition, int[]> paintedOver = new HashMap<>();
		try
		{
			chosen.keySet().removeIf(def -> Arrays.stream(def.getModels())
				.anyMatch(part -> RetroRigVerifier.decodeRetroModel(retro, part) == null));
			for (RetroNpcDefinition def : chosen.keySet())
			{
				paintedOver.put(def, paintedOver(retro, def.getModels()));
			}
		}
		finally
		{
			retro.close();
		}

		List<RetroHumanEntry> entries = new ArrayList<>();
		chosen.entrySet().stream()
			.sorted((a, b) -> Integer.compare(a.getKey().getId(), b.getKey().getId()))
			.forEach(e ->
			{
				RetroNpcDefinition def = e.getKey();
				int[] ids = e.getValue().stream().mapToInt(Integer::intValue).sorted().toArray();
				short[] find = def.getOriginalColors() == null ? new short[0] : def.getOriginalColors();
				short[] replace = def.getReplacementColors() == null ? new short[0] : def.getReplacementColors();
				entries.add(new RetroHumanEntry(def.getId(), def.getName(), ids, def.getModels(),
					def.getStanceAnimation() != -1 ? def.getStanceAnimation() : 808, def.getWalkAnimation(),
					def.getScaleXZ(), def.getScaleY(), find, replace, paintedOver.get(def)));
			});
		return entries;
	}

	/** The candidate sharing the most recolor pairs, then the most parts, then the lowest id. */
	static RetroNpcDefinition bestMatch(NpcDefinition live, List<RetroNpcDefinition> candidates)
	{
		Set<String> livePairs = pairs(live.recolorToFind, live.recolorToReplace);
		Set<Integer> liveParts = new HashSet<>();
		for (int part : live.models)
		{
			liveParts.add(part);
		}

		RetroNpcDefinition best = null;
		int bestPairs = -1;
		int bestParts = -1;
		for (RetroNpcDefinition def : candidates)
		{
			int sharedPairs = 0;
			for (String pair : pairs(def.getOriginalColors(), def.getReplacementColors()))
			{
				sharedPairs += livePairs.contains(pair) ? 1 : 0;
			}
			int sharedParts = 0;
			for (int part : def.getModels())
			{
				sharedParts += liveParts.contains(part) ? 1 : 0;
			}
			if (sharedPairs > bestPairs || (sharedPairs == bestPairs && sharedParts > bestParts))
			{
				best = def;
				bestPairs = sharedPairs;
				bestParts = sharedParts;
			}
		}
		return best;
	}

	/** Every 2005 recolor pair still on the live NPC, or with none to go on, all but two parts. */
	static boolean isCertain(NpcDefinition live, RetroNpcDefinition def)
	{
		Set<String> defPairs = pairs(def.getOriginalColors(), def.getReplacementColors());
		if (!defPairs.isEmpty())
		{
			return pairs(live.recolorToFind, live.recolorToReplace).containsAll(defPairs);
		}

		Set<Integer> liveParts = new HashSet<>();
		for (int part : live.models)
		{
			liveParts.add(part);
		}
		int shared = 0;
		for (int part : def.getModels())
		{
			shared += liveParts.contains(part) ? 1 : 0;
		}
		return shared >= def.getModels().length - 2;
	}

	private static Set<String> pairs(short[] find, short[] replace)
	{
		Set<String> pairs = new HashSet<>();
		if (find != null && replace != null)
		{
			for (int i = 0; i < Math.min(find.length, replace.length); i++)
			{
				pairs.add(find[i] + ">" + replace[i]);
			}
		}
		return pairs;
	}

	private static String key(String name)
	{
		return name.toLowerCase(Locale.ROOT).trim();
	}

	/** The hand-built mappings win, so the generator has to know what they already cover. */
	private static void loadHandBuiltMappings() throws IOException
	{
		try (InputStream in = RetroNpcSwapperPlugin.class.getResourceAsStream("npc-mappings.json"))
		{
			if (in == null)
			{
				throw new IOException("npc-mappings.json resource is missing");
			}
			RetroNpcMapping.load(new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
				new TypeToken<List<RetroNpcMappingEntry>>() {}.getType()));
		}
	}

	/** How near a part's vertex must lie to another part's surface to count as lying on it. */
	private static final float ON_SURFACE = 1.5f;

	/** The share of a part's vertices that must lie on another part for it to be painted on that part. */
	private static final float PAINTED_SHARE = 0.6f;

	/**
	 * The pairs of parts, lower then upper, where 2005 drew the upper on the lower by priority: at
	 * least {@link #PAINTED_SHARE} of the upper's vertices lie on the lower's surface - a collar on
	 * a shirt, an apron on a skirt. A depth-buffered renderer cannot tell such faces apart from the
	 * surface under them and flickers between the two, so the plugin lifts the upper in front, as
	 * it does for the hand-built humans' pairs. Where two parts each lie on the other, the smaller
	 * is the upper.
	 */
	static int[] paintedOver(RetroCacheReader retro, int[] parts)
	{
		List<net.runelite.cache.definitions.ModelDefinition> meshes = new ArrayList<>();
		for (int part : parts)
		{
			meshes.add(RetroRigVerifier.decodeRetroModel(retro, part));
		}

		List<Integer> pairs = new ArrayList<>();
		for (int upper = 0; upper < parts.length; upper++)
		{
			for (int lower = 0; lower < parts.length; lower++)
			{
				if (upper == lower || parts[upper] == parts[lower])
				{
					continue;
				}
				net.runelite.cache.definitions.ModelDefinition up = meshes.get(upper);
				net.runelite.cache.definitions.ModelDefinition low = meshes.get(lower);
				if (onSurfaceShare(up, low) >= PAINTED_SHARE
					&& (onSurfaceShare(low, up) < PAINTED_SHARE || up.vertexCount < low.vertexCount))
				{
					pairs.add(parts[lower]);
					pairs.add(parts[upper]);
				}
			}
		}
		return pairs.stream().mapToInt(Integer::intValue).toArray();
	}

	/** The share of {@code part}'s vertices within {@link #ON_SURFACE} of one of {@code surface}'s faces. */
	static float onSurfaceShare(net.runelite.cache.definitions.ModelDefinition part,
		net.runelite.cache.definitions.ModelDefinition surface)
	{
		if (part.vertexCount == 0)
		{
			return 0;
		}
		int on = 0;
		for (int v = 0; v < part.vertexCount; v++)
		{
			float px = part.vertexX[v];
			float py = part.vertexY[v];
			float pz = part.vertexZ[v];
			for (int f = 0; f < surface.faceCount; f++)
			{
				if (distanceToTriangle(px, py, pz, surface, f) <= ON_SURFACE)
				{
					on++;
					break;
				}
			}
		}
		return on / (float) part.vertexCount;
	}

	/** The distance from a point to one face of a mesh. */
	private static float distanceToTriangle(float px, float py, float pz,
		net.runelite.cache.definitions.ModelDefinition mesh, int face)
	{
		int a = mesh.faceIndices1[face];
		int b = mesh.faceIndices2[face];
		int c = mesh.faceIndices3[face];
		float[] p = {px, py, pz};
		float[] A = {mesh.vertexX[a], mesh.vertexY[a], mesh.vertexZ[a]};
		float[] B = {mesh.vertexX[b], mesh.vertexY[b], mesh.vertexZ[b]};
		float[] C = {mesh.vertexX[c], mesh.vertexY[c], mesh.vertexZ[c]};
		float[] closest = closestOnTriangle(p, A, B, C);
		float dx = p[0] - closest[0];
		float dy = p[1] - closest[1];
		float dz = p[2] - closest[2];
		return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	/** The closest point of a triangle to a point (Ericson, Real-Time Collision Detection, 5.1.5). */
	private static float[] closestOnTriangle(float[] p, float[] a, float[] b, float[] c)
	{
		float[] ab = sub(b, a);
		float[] ac = sub(c, a);
		float[] ap = sub(p, a);
		float d1 = dot(ab, ap);
		float d2 = dot(ac, ap);
		if (d1 <= 0 && d2 <= 0)
		{
			return a;
		}
		float[] bp = sub(p, b);
		float d3 = dot(ab, bp);
		float d4 = dot(ac, bp);
		if (d3 >= 0 && d4 <= d3)
		{
			return b;
		}
		float vc = d1 * d4 - d3 * d2;
		if (vc <= 0 && d1 >= 0 && d3 <= 0)
		{
			float v = d1 / (d1 - d3);
			return add(a, scale(ab, v));
		}
		float[] cp = sub(p, c);
		float d5 = dot(ab, cp);
		float d6 = dot(ac, cp);
		if (d6 >= 0 && d5 <= d6)
		{
			return c;
		}
		float vb = d5 * d2 - d1 * d6;
		if (vb <= 0 && d2 >= 0 && d6 <= 0)
		{
			float w = d2 / (d2 - d6);
			return add(a, scale(ac, w));
		}
		float va = d3 * d6 - d5 * d4;
		if (va <= 0 && (d4 - d3) >= 0 && (d5 - d6) >= 0)
		{
			float w = (d4 - d3) / ((d4 - d3) + (d5 - d6));
			return add(b, scale(sub(c, b), w));
		}
		float denom = 1f / (va + vb + vc);
		float v = vb * denom;
		float w = vc * denom;
		return add(a, add(scale(ab, v), scale(ac, w)));
	}

	private static float[] sub(float[] x, float[] y)
	{
		return new float[]{x[0] - y[0], x[1] - y[1], x[2] - y[2]};
	}

	private static float[] add(float[] x, float[] y)
	{
		return new float[]{x[0] + y[0], x[1] + y[1], x[2] + y[2]};
	}

	private static float[] scale(float[] x, float s)
	{
		return new float[]{x[0] * s, x[1] * s, x[2] * s};
	}

	private static float dot(float[] x, float[] y)
	{
		return x[0] * y[0] + x[1] * y[1] + x[2] * y[2];
	}

	/** Every part the humans name, for the bundle. */
	static int[] partsOf(List<RetroHumanEntry> entries)
	{
		return entries.stream().flatMapToInt(e -> Arrays.stream(e.getModelIds())).distinct().sorted().toArray();
	}

	/** Every pose the humans stand or walk in, for the bundle. */
	static int[] posesOf(List<RetroHumanEntry> entries)
	{
		return entries.stream().flatMapToInt(e -> Arrays.stream(new int[]{e.getIdleAnim(), e.getWalkAnim()}))
			.filter(id -> id != -1).distinct().sorted().toArray();
	}

	/** Reads the committed resource, as the plugin does. */
	static List<RetroHumanEntry> readCommitted() throws IOException
	{
		try (InputStream in = RetroNpcSwapperPlugin.class.getResourceAsStream("retro-humans.json"))
		{
			if (in == null)
			{
				throw new IOException("retro-humans.json resource is missing - run ./gradlew generateHumanMappings");
			}
			return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
				new TypeToken<List<RetroHumanEntry>>() {}.getType());
		}
	}
}
