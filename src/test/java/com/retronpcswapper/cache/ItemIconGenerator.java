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
import com.retronpcswapper.RetroItemIcon;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.runelite.cache.IndexType;
import net.runelite.cache.ItemManager;
import net.runelite.cache.definitions.ItemDefinition;
import net.runelite.cache.definitions.ModelDefinition;
import net.runelite.cache.definitions.loaders.ModelLoader;
import net.runelite.cache.fs.Archive;
import net.runelite.cache.fs.Store;

/**
 * Dev-only tool that writes retro-items.json: every item whose 2005 inventory model, recoloured as
 * its 2005 definition recolours it, looks different from the live item's - and is still in the live
 * cache, under some model id, so the item definition can be pointed at it.
 *
 * <p>Of the items 2005 drew differently, most cannot be listed: their 2005 model is no longer in the
 * live cache in any form - the 2005 chainbodies, two-handed swords and buckets among them - and an
 * item definition can only point at a model the live cache holds.
 *
 * <p>An item is matched to its 2005 self by id and name. Kept only when the 2005 zoom and offsets
 * are the live ones, as the plugin can set the model, angles and colours but not those; and only
 * when every texture it draws is still in the live cache (see {@link RetroTextureMap}). "Looks
 * different" is {@link SceneryGenerator#looksDifferent}, the scenery's test. Noted items and
 * placeholders follow their base item at runtime and are not listed.
 *
 * <p>Run with {@code ./gradlew generateItemIcons} from the repo root, with the Feb-2005 cache in
 * {@code retrocache/2005cache} and the live cache where {@link RetroAssetGenerator} looks for it.
 * Lives in the test sourceSet and never ships.
 */
public class ItemIconGenerator
{
	static final Path OUTPUT_PATH = Paths.get("src/main/resources/com/retronpcswapper/retro-items.json");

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

		List<RetroItemIcon> icons = build(febDir, liveDir);
		Gson gson = new Gson();
		try (Writer out = Files.newBufferedWriter(OUTPUT_PATH, StandardCharsets.UTF_8))
		{
			out.write("[\n");
			for (int i = 0; i < icons.size(); i++)
			{
				out.write(gson.toJson(icons.get(i)));
				out.write(i + 1 < icons.size() ? ",\n" : "\n");
			}
			out.write("]\n");
		}
		System.out.println("Wrote " + icons.size() + " item icons to " + OUTPUT_PATH);
	}

	static List<RetroItemIcon> build(File febDir, File liveDir) throws IOException
	{
		Map<Integer, RetroItemDecoder.Item> feb = RetroItemDecoder.decode(febDir);
		RetroCacheReader retro = new RetroCacheReader(febDir);
		if (!retro.init())
		{
			throw new IOException("Could not read the Feb-2005 cache at " + febDir.getAbsolutePath());
		}

		List<RetroItemIcon> icons = new ArrayList<>();
		try (Store store = new Store(liveDir))
		{
			store.load();
			RetroTextureMap textures = RetroTextureMap.build(retro, store);
			ItemManager items = new ItemManager(store);
			items.load();

			// Where each mesh the live cache holds lives, by its content
			Map<Long, Integer> liveModels = new HashMap<>();
			for (Archive archive : store.getIndex(IndexType.MODELS).getArchives())
			{
				ModelDefinition model = load(store, archive.getArchiveId());
				if (model != null)
				{
					liveModels.putIfAbsent(contentHash(model), archive.getArchiveId());
				}
			}

			for (RetroItemDecoder.Item old : new TreeMap<>(feb).values())
			{
				ItemDefinition live = items.getItem(old.getId());
				if (old.getName() == null || old.getInventoryModel() < 0 || old.getCertTemplate() != -1
					|| live == null || live.name == null || !live.name.equalsIgnoreCase(old.getName())
					|| live.notedTemplate != -1 || live.placeholderTemplateId != -1)
				{
					continue;
				}
				if (old.getZoom2d() != live.zoom2d || old.getXOffset2d() != live.xOffset2d
					|| old.getYOffset2d() != live.yOffset2d)
				{
					continue;
				}

				ModelDefinition oldMesh = RetroRigVerifier.decodeRetroModel(retro, old.getInventoryModel());
				Integer model = oldMesh == null ? null : liveModels.get(contentHash(oldMesh));
				ModelDefinition liveMesh = load(store, live.inventoryModel);
				if (model == null || liveMesh == null || oldMesh.vertexCount == 0)
				{
					continue;
				}

				// The 2005 recolours split as the client applies them live: a pair whose colour is a
				// texture the model draws retextures it, as in 2005
				Set<Integer> used = usedTextures(oldMesh);
				List<short[]> colours = new ArrayList<>();
				List<short[]> retextures = new ArrayList<>();
				boolean drawable = true;
				Set<Integer> drawn = new HashSet<>(used);
				for (int pair = 0; pair < old.getColorFind().length; pair++)
				{
					short find = old.getColorFind()[pair];
					short replace = old.getColorReplace()[pair];
					if (used.contains((int) find))
					{
						int liveFind = textures.liveTexture(find);
						int liveReplace = textures.liveTexture(replace);
						drawable &= liveFind >= 0 && liveReplace >= 0;
						drawn.remove((int) find);
						drawn.add((int) replace);
						retextures.add(new short[]{(short) liveFind, (short) liveReplace});
					}
					else
					{
						colours.add(new short[]{find, replace});
					}
				}
				for (int texture : drawn)
				{
					drawable &= textures.liveTexture(texture) >= 0;
				}
				if (!drawable)
				{
					continue;
				}

				ModelDefinition oldDrawn = recoloured(oldMesh, old.getColorFind(), old.getColorReplace());
				ModelDefinition liveDrawn = recoloured(liveMesh, live.colorFind, live.colorReplace);
				boolean angled = old.getXan2d() != live.xan2d || old.getYan2d() != live.yan2d || old.getZan2d() != live.zan2d;
				if (!angled && !SceneryGenerator.looksDifferent(oldDrawn, liveDrawn, 128, 128, 128, 0))
				{
					continue;
				}

				icons.add(new RetroItemIcon(old.getId(), old.getName(), model, old.getXan2d(), old.getYan2d(),
					old.getZan2d(), column(colours, 0), column(colours, 1), column(retextures, 0), column(retextures, 1)));
			}
		}
		finally
		{
			retro.close();
		}
		return icons;
	}

	private static Set<Integer> usedTextures(ModelDefinition mesh)
	{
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
		return used;
	}

	/** A copy of the mesh with a definition's colour pairs applied to its flat faces. */
	private static ModelDefinition recoloured(ModelDefinition mesh, short[] find, short[] replace)
	{
		if (find == null || find.length == 0)
		{
			return mesh;
		}
		ModelDefinition copy = new ModelDefinition();
		copy.vertexCount = mesh.vertexCount;
		copy.vertexX = mesh.vertexX;
		copy.vertexY = mesh.vertexY;
		copy.vertexZ = mesh.vertexZ;
		copy.faceCount = mesh.faceCount;
		copy.faceIndices1 = mesh.faceIndices1;
		copy.faceIndices2 = mesh.faceIndices2;
		copy.faceIndices3 = mesh.faceIndices3;
		copy.faceTextures = mesh.faceTextures;
		copy.faceRenderTypes = mesh.faceRenderTypes;
		copy.faceColors = mesh.faceColors.clone();
		for (int face = 0; face < copy.faceCount; face++)
		{
			for (int pair = 0; pair < find.length; pair++)
			{
				if (copy.faceColors[face] == find[pair])
				{
					copy.faceColors[face] = replace[pair];
					break;
				}
			}
		}
		return copy;
	}

	private static short[] column(List<short[]> pairs, int index)
	{
		short[] out = new short[pairs.size()];
		for (int i = 0; i < out.length; i++)
		{
			out[i] = pairs.get(i)[index];
		}
		return out;
	}

	/** A mesh's content - positions, faces, colours and textures - as one number. */
	static long contentHash(ModelDefinition mesh)
	{
		long hash = 1125899906842597L;
		hash = 31 * hash + mesh.vertexCount;
		hash = 31 * hash + mesh.faceCount;
		for (int v = 0; v < mesh.vertexCount; v++)
		{
			hash = 31 * hash + mesh.vertexX[v];
			hash = 31 * hash + mesh.vertexY[v];
			hash = 31 * hash + mesh.vertexZ[v];
		}
		for (int f = 0; f < mesh.faceCount; f++)
		{
			hash = 31 * hash + mesh.faceIndices1[f];
			hash = 31 * hash + mesh.faceIndices2[f];
			hash = 31 * hash + mesh.faceIndices3[f];
			hash = 31 * hash + mesh.faceColors[f];
			hash = 31 * hash + (mesh.faceTextures == null ? -1 : mesh.faceTextures[f]);
		}
		return hash;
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
}
