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

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;

/**
 * Restores the 2005 inventory icons, and with them the models on the ground, of every item in
 * retro-items.json: the item definition is pointed at the 2005 model, which the live cache still
 * holds, with the 2005 angles and colours. Only items whose 2005 zoom and offsets are the live ones
 * are listed - those two cannot be set - so each icon frames as it did.
 *
 * <p>Noted items and bank placeholders draw the base item's model onto their template, so they
 * follow the base item. The anti-dragon shields are left to {@link RetroShieldSwapper}.
 */
@Singleton
public class RetroItemIconSwapper
{
	@Inject
	private Client client;

	private Map<Integer, RetroItemIcon> icons = Collections.emptyMap();

	/** Whether the icons are applied, as of the last item cache reset. Read from the renderer's threads. */
	private volatile boolean active;

	void load(List<RetroItemIcon> entries)
	{
		Map<Integer, RetroItemIcon> byId = new HashMap<>();
		if (entries != null)
		{
			for (RetroItemIcon icon : entries)
			{
				if (!RetroShieldSwapper.isShieldItem(icon.getId()))
				{
					byId.put(icon.getId(), icon);
				}
			}
		}
		icons = byId;
	}

	int size()
	{
		return icons.size();
	}

	/** Points a freshly built item definition at its 2005 model, when it has one. */
	public void onPostItemComposition(ItemComposition composition)
	{
		if (!active)
		{
			return;
		}
		RetroItemIcon icon = icons.get(composition.getId());
		if (icon == null)
		{
			return;
		}

		composition.setInventoryModel(icon.getModel());
		composition.setXan2d(icon.getXan2d());
		composition.setYan2d(icon.getYan2d());
		composition.setZan2d(icon.getZan2d());
		composition.setColorToReplace(icon.getColorFind());
		composition.setColorToReplaceWith(icon.getColorReplace());
		composition.setTextureToReplace(icon.getTextureFind());
		composition.setTextureToReplaceWith(icon.getTextureReplace());
	}

	/** Applies or removes the icons, resetting the client's item caches only on a real change. */
	public void refresh(boolean wanted)
	{
		if (wanted != active)
		{
			active = wanted;
			client.getItemCompositionCache().reset();
			client.getItemModelCache().reset();
			client.getItemSpriteCache().reset();
		}
	}

	public void shutDown()
	{
		refresh(false);
	}
}
