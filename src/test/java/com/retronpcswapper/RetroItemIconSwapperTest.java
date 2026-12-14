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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.runelite.api.ItemComposition;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The item icons read from retro-items.json, and how they are put on an item definition. */
public class RetroItemIconSwapperTest
{
	private static List<RetroItemIcon> icons() throws Exception
	{
		try (InputStream in = RetroNpcSwapperPlugin.class.getResourceAsStream("retro-items.json"))
		{
			assertNotNull("retro-items.json must ship", in);
			return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
				new TypeToken<List<RetroItemIcon>>() {}.getType());
		}
	}

	@Test
	public void testTheResourceIsWellFormed() throws Exception
	{
		List<RetroItemIcon> icons = icons();
		assertFalse(icons.isEmpty());
		for (RetroItemIcon icon : icons)
		{
			assertTrue(icon.getName(), icon.getModel() >= 0);
			assertTrue(icon.getName(), icon.getColorFind().length == icon.getColorReplace().length);
			assertTrue(icon.getName(), icon.getTextureFind().length == icon.getTextureReplace().length);
			assertFalse("The shield is RetroShieldSwapper's", RetroShieldSwapper.isShieldItem(icon.getId()));
		}
	}

	@Test
	public void testAnIconIsAppliedOnlyWhileActive() throws Exception
	{
		RetroItemIcon icon = icons().get(0);
		RetroItemIconSwapper swapper = new RetroItemIconSwapper();
		swapper.load(icons());

		ItemComposition composition = mock(ItemComposition.class);
		when(composition.getId()).thenReturn(icon.getId());
		swapper.onPostItemComposition(composition);
		verify(composition, never()).setInventoryModel(anyInt());
	}

	@Test
	public void testOtherItemsAreLeftAlone() throws Exception
	{
		RetroItemIconSwapper swapper = new RetroItemIconSwapper();
		swapper.load(icons());
		ItemComposition composition = mock(ItemComposition.class);
		when(composition.getId()).thenReturn(ItemID.ANTIDRAGONBREATHSHIELD);
		swapper.onPostItemComposition(composition);
		verify(composition, never()).setInventoryModel(anyInt());
	}
}
