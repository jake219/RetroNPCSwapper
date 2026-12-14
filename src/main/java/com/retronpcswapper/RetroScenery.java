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
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameObject;
import net.runelite.api.GroundObject;
import net.runelite.api.TileObject;
import net.runelite.api.WallObject;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ObjectID;

/**
 * The scenery restored to its 2005 model, one constant per config toggle's worth.
 * <p>
 * Each names its 2005 mesh, carried in the bundle under its 2005 model id, and the live objects
 * it stands in for. Those are keyed by live id, never by the 2005 definition's: many 2005 object
 * ids now belong to something else entirely. The lighting is the 2005 definition's own (loc
 * opcodes 29 and 39), from {@code ./gradlew dumpRetroObjectDefinitions}.
 */
enum RetroScenery
{
	/** 2005 def 908. The live object and model id survive, but the mesh behind the id is the Magical symbol. */
	MYSTICAL_WALL_CHART(Placement.WALL_DECORATION, 2086, 50, 0, ObjectID.WITCHESWALLCHART),

	/**
	 * 2005 def 884, mesh 1410. The live id holds a rebuilt well, scaled 90/100/90 by its definition
	 * to fit; the 2005 mesh needs no scale. Varrock's wells were re-placed by the 2007 rework as
	 * their own object, 3646 on a new model 25044 - in 2005 that id was an unrelated ground
	 * decoration - but it is the same plain well at the same size, so it takes the 2005 one too.
	 * Later wells drawn from the live mesh - Keldagrim, Rellekka, Falador, the gnome well - are
	 * left alone: they never had a 2005 look, and their recolours target colours the 2005 mesh
	 * does not use.
	 */
	WELL(Placement.GAME_OBJECT, 1410, 0, 0, ObjectID.WELL, ObjectID.FAI_VARROCK_WELL),

	/**
	 * 2005 def 388, mesh 1951 - the Draynor Manor wardrobe. The live id holds a rebuilt wardrobe
	 * that carries its texture-26 panel as a second model, 5531; the 2005 mesh has the panel
	 * built in, so hiding the object hides both. Fenkenstrain's broom cupboard was the same mesh
	 * on a 1x2 footprint in 2005 (def 5156), and the untinted Dragon Slayer and broom cupboard
	 * copies follow it. The recolored copies - Draynor village, Sithik, the Grim witch's house,
	 * Kourend, Mistmyst - are left alone, for the same reason as the later wells.
	 */
	WARDROBE(Placement.GAME_OBJECT, 1951, 0, 0, ObjectID.SPOOKYWARDROBE,
		ObjectID.DRAGONSLAYER_SPOOKYWARDROBE, ObjectID.FENK_BROOMCUPBOARD, ObjectID.DEAL_BROOMCUPBOARD),

	/** 2005 def 389, mesh 1953: the same wardrobe opened, and its copies as for {@link #WARDROBE}. */
	WARDROBE_OPEN(Placement.GAME_OBJECT, 1953, 0, 0, ObjectID.SPOOKYWARDROBE_OPEN,
		ObjectID.DRAGONSLAYER_SPOOKYWARDROBE_OPEN, ObjectID.FENK_BROOMCUPBOARD_OPEN,
		ObjectID.DEAL_BROOMCUPBOARD_OPEN),

	/** 2005 def 390, mesh 1949: opened, with the skeleton inside. Its only copy is recolored. */
	WARDROBE_OPEN_SKELETON(Placement.GAME_OBJECT, 1949, 0, 0, ObjectID.SPOOKYWARDROBE_OPEN_SKELETON),

	/**
	 * 2005 def 1281, mesh 1571. The live id is the same oak touched up - 61% of the 2005 vertex
	 * positions, eight fewer faces - and the exact 2005 copy at 8288 is shrunk to 80/128, so the
	 * mesh comes from the bundle. The live oak's trunk recolour is the live repaint, not the 2005
	 * look, so it is not carried. The untinted copies - Tutorial Island's, the group ironman oak -
	 * and the copies sharing the live oak's own recolour follow it; the 4x4 Avium oak, drawn at
	 * 160/190, and the snowy Christmas oak are left alone.
	 */
	OAK_TREE(Placement.GAME_OBJECT, 1571, 0, 0, ObjectID.OAKTREE, ObjectID.NEWBIEOAKTREE,
		ObjectID.TUT2_OAK, ObjectID.TUT2_OAK_NOOP, ObjectID.TREE_OAK_DEFAULT01, ObjectID.OAKTREE_NOOP,
		ObjectID.GIM_OAKTREE),

	/**
	 * 2005 def 1306, mesh 1693. Unlike the rest, the 2005 mesh survives at its id untouched - every
	 * vertex and face color - and simply went unused when the live magic tree moved to model 7978,
	 * so it is drawn straight from the live cache. The untinted copies on 7978 follow; the farming
	 * patch's growth stage on it does not, or one stage of eleven would grow into a 2005 tree.
	 * A magic tree placed as 10835 - a parent switching by varbit 4153 between this tree and its
	 * stump - stays live: the swapper knows an object by the id placed in the map, not the child
	 * the client resolves it to.
	 */
	MAGIC_TREE(Source.LIVE_CACHE, Placement.GAME_OBJECT, 1693, 0, 0, ObjectID.MAGICTREE,
		ObjectID.CRAB_MAGICTREE, ObjectID.CRAB_MAGICTREE_NOOP),

	/**
	 * 2005 def 611, mesh 1453. The live id holds a rebuilt bench (4% vertex overlap). Port
	 * Sarim's untinted copy follows; the recolored garden, Pirate's Treasure, Falador and Clan
	 * Wars copies are left alone, as the later wells are.
	 */
	PICNIC_BENCH(Placement.GAME_OBJECT, 1453, 0, 0, ObjectID.PICNICBENCH, ObjectID.SARIM_PICNICBENCH),

	/**
	 * The November 2005 cache's def 8689: body 8237 and the stool and bucket 8239
	 */
	DAIRY_COW(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{8237, 8239}, 20, 20, AnimationID.COW_CHEWS_GRASS,
		new short[]{26, 30}, new short[]{142, 142}, ObjectID.FAT_COW, ObjectID.FAT_COW_FAWEST),

	/**
	 * Zanaris's dairy cow, which came after 2005 and is {@link #DAIRY_COW} wearing a recolor of its
	 * own.
	 */
	FAIRY_DAIRY_COW(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{8237, 8239}, 20, 20, AnimationID.COW_CHEWS_GRASS,
		new short[]{26, 30, 7566}, new short[]{142, 142, 142}, ObjectID.FAIRY_FAT_COW),

	/** 2005 def 407 "Henge", mesh 1416: the Varrock stone circle's four cardinal stones. */
	STONE_CIRCLE_HENGE(Source.LIVE_CACHE, Placement.GAME_OBJECT, 1416, 0, 0, Turn.QUARTER,
		ObjectID.QIP_DS_STONE_WALL_SMALL),

	/** 2005 def 408 "Henge", mesh 1422: its four diagonal stones. */
	STONE_CIRCLE_CORNER_HENGE(Source.LIVE_CACHE, Placement.GAME_OBJECT, 1422, 0, 0, Turn.HALF,
		ObjectID.QIP_DS_STONE_WALL_LARGE),

	/** 2005 def 413 "Dolmen", mesh 1470. 2005 had no quest states, so every live table state takes it. */
	STONE_CIRCLE_DOLMEN(Source.LIVE_CACHE, Placement.GAME_OBJECT, 1470, 0, 0, Turn.THREE_QUARTERS,
		ObjectID.QIP_DS_STONE_TABLE, ObjectID.QIP_DS_STONE_TABLE_INTACT, ObjectID.QIP_DS_STONE_TABLE_EXPLOSION,
		ObjectID.QIP_DS_STONE_TABLE_SUMMONING, ObjectID.QIP_DS_STONE_TABLE_DESTROYED),

	/** The live circle's upper storey, which 2005 did not have. */
	STONE_CIRCLE_UPPER(Source.NONE, Placement.GAME_OBJECT, -1, 0, 0,
		ObjectID.QIP_DS_STONE_WALL_LARGE_TOP, ObjectID.QIP_DS_STONE_WALL_TOP_DOME,
		ObjectID.QIP_DS_STONE_WALL_LARGE_TOP_DOME2, ObjectID.QIP_DS_STONE_WALL_SMALL_TOP,
		ObjectID.QIP_DS_STONE_WALL_SMALL_TOP_DOME),

	/** The husk the live Kalphite Queen leaves as she emerges. 2005 had none; follows Kalphites. */
	KALPHITE_QUEEN_LEGS(Source.NONE, Placement.GAME_OBJECT, -1, 0, 0,
		ObjectID.KALPHITE_UPDATE_QUEEN_EMERGING_LEGS),

	// Everything below, to the end marker, is written by SceneryGenerator - see its class comment.
	// Regenerate rather than edit by hand: ./gradlew generateScenery, then generateRetroAssets
	// BEGIN GENERATED SCENERY
	/** 2005 def 2619 "Barrel", mesh 1460, intact in the live cache. */
	CLASSIC_BARREL_1460(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1460}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GERTRUDEEMPTY_BARREL, ObjectID.THMINEBARREL_EMPTY),

	/** 2005 def 875 "Bath", mesh 1284. */
	CLASSIC_BATH_1284(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1284}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BATH, 47956),

	/** 2005 def 432 "Bed", mesh 1955. */
	CLASSIC_BED_1955(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1955}, 0, 0, -1, Turn.QUARTER,
		new short[]{}, new short[]{},
		ObjectID.SPOOKYBED),

	/** 2005 def 4121 "Black Chest", mesh 1249. */
	CLASSIC_BLACK_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 0, 926},
		ObjectID.SHADECHEST_BLACK_BLOODRED),

	/** 2005 def 4122 "Black Chest", mesh 1249. */
	CLASSIC_BLACK_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 0, 7070},
		ObjectID.SHADECHEST_BLACK_BROWN),

	/** 2005 def 4123 "Black Chest", mesh 1249. */
	CLASSIC_BLACK_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 0, 960},
		ObjectID.SHADECHEST_BLACK_CRIMSON),

	/** 2005 def 4124 "Black Chest", mesh 1249. */
	CLASSIC_BLACK_CHEST_1249_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 0, 8},
		ObjectID.SHADECHEST_BLACK_BLACK),

	/** 2005 def 4125 "Black Chest", mesh 1249. */
	CLASSIC_BLACK_CHEST_1249_5(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 0, -13418},
		ObjectID.SHADECHEST_BLACK_PURPLE),

	/** 2005 def 2678 "Bookcase", mesh 1263. */
	CLASSIC_BOOKCASE_1263(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1263}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CAPT_SIAD_BOOKCASE, ObjectID.SLUG2_BOOKCASE, ObjectID.FAI_FALADOR_BOOKCASE_WIDE),

	/** 2005 def 157 "Bookcase", mesh 1764, intact in the live cache. */
	CLASSIC_BOOKCASE_1764(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1764}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{23, 9098},
		ObjectID.HAUNTEDBOOKCASEOPEN),

	/** 2005 def 3396 "Boxes", mesh 2138, intact in the live cache. */
	CLASSIC_BOXES_2138(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2138}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ELEMENTAL_WORKSHOP_BOX_3, ObjectID.ELEMENTAL_WORKSHOP_BOX_4),

	/** 2005 def 2618 "Broken fence", mesh 971, intact in the live cache. */
	CLASSIC_BROKEN_FENCE_971(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{971}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GERTRUDEFENCE),

	/** 2005 def 4111 "Bronze Chest", mesh 1249. */
	CLASSIC_BRONZE_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 5652, 926},
		ObjectID.SHADECHEST_BRONZE_BLOODRED),

	/** 2005 def 4112 "Bronze Chest", mesh 1249. */
	CLASSIC_BRONZE_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 5652, 7070},
		ObjectID.SHADECHEST_BRONZE_BROWN),

	/** 2005 def 4113 "Bronze Chest", mesh 1249. */
	CLASSIC_BRONZE_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 5652, 960},
		ObjectID.SHADECHEST_BRONZE_CRIMSON),

	/** 2005 def 4114 "Bronze Chest", mesh 1249. */
	CLASSIC_BRONZE_CHEST_1249_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 5652, 8},
		ObjectID.SHADECHEST_BRONZE_BLACK),

	/** 2005 def 4115 "Bronze Chest", mesh 1249. */
	CLASSIC_BRONZE_CHEST_1249_5(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 5652, -13418},
		ObjectID.SHADECHEST_BRONZE_PURPLE),

	/** 2005 def 307 "Cart", mesh 1480. */
	CLASSIC_CART_1480(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1480}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CART, 41457),

	/** 2005 def 5352 "Cart", mesh 1480. */
	CLASSIC_CART_1480_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1480}, 0, 0, -1, Turn.NONE,
		new short[]{7582, 7830, 33}, new short[]{10776, 11024, 21526},
		ObjectID.AHOY_CART),

	/** 2005 def 2194 "Chest", mesh 1226. */
	CLASSIC_CHEST_1226(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.OPENDUNGEONCHEST, ObjectID.BROKENSAMPLECHESTCLOSED,
		ObjectID.QIP_OBS_DUNGEON_CHEST_OPEN, ObjectID.QIP_OBS_DUNGEON_CHEST_OPEN2,
		ObjectID.QIP_OBS_DUNGEON_CHEST_OPEN3, ObjectID.QIP_OBS_KEEP_CHEST_OPEN),

	/** 2005 def 2404 "Chest", mesh 1226. */
	CLASSIC_CHEST_1226_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.PHOENIXOPENCHEST),

	/** 2005 def 2079 "Chest", mesh 1249. */
	CLASSIC_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PIRATECHEST, ObjectID.SHUTDUNGEONCHEST, ObjectID.CAPTAIN_SIADS_CHEST_CLOSED),

	/** 2005 def 2403 "Chest", mesh 1249. */
	CLASSIC_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.PHOENIXSHUTCHEST),

	/** 2005 def 2615 "Coffin", mesh 1362, intact in the live cache. */
	CLASSIC_COFFIN_1362(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1362}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.VAMPCOFFINOPEN),

	/** 2005 def 2145 "Coffin", mesh 1365, intact in the live cache. */
	CLASSIC_COFFIN_1365(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1365}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHUTGHOSTCOFFIN),

	/** 2005 def 2791 "Counter", mesh 723, intact in the live cache. */
	CLASSIC_COUNTER_723(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{723}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ROCKCOUNTER, ObjectID.EMPTY_ROCK_CAKE_COUNTER),

	/** 2005 def 3399 "Crate", mesh 2138, intact in the live cache. */
	CLASSIC_CRATE_2138(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2138}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ELEMENTAL_WORKSHOP_BOX_6),

	/** 2005 def 1 "Crate", mesh 2141, intact in the live cache. */
	CLASSIC_CRATE_2141(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2141}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MCANNONCRATEBOY, ObjectID.MCANNON_CRATES2),

	/** 2005 def 2620 "Crate", mesh 2141, intact in the live cache. */
	CLASSIC_CRATE_2141_2(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2141}, 0, 0, -1, Turn.NONE,
		new short[]{5, 22}, new short[]{16, 16},
		ObjectID.GERTRUDEEMPTY_CRATE, ObjectID.KR_BKF_BASEMENT_CRATE),

	/** 2005 def 3394 "Crate", mesh 2141, intact in the live cache. */
	CLASSIC_CRATE_2141_3(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2141}, 0, 0, -1, Turn.NONE,
		new short[]{22}, new short[]{16},
		ObjectID.ELEMENTAL_WORKSHOP_BOX_1, ObjectID.ELEMENTAL_WORKSHOP_BOX_8,
		ObjectID.ELEM_CRATE_1, ObjectID.ELEMENTAL_WORKSHOP_2_BOX_1,
		ObjectID.ELEMENTAL_WORKSHOP_2_BOX_8, 60054),

	/** 2005 def 1990 "Crate", mesh 2142, intact in the live cache. */
	CLASSIC_CRATE_2142(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2142}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GOLRIE_CRATE_WATERFALL_QUEST),

	/** 2005 def 3395 "Crate", mesh 2142, intact in the live cache. */
	CLASSIC_CRATE_2142_2(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2142}, 0, 0, -1, Turn.NONE,
		new short[]{22}, new short[]{16},
		ObjectID.ELEMENTAL_WORKSHOP_BOX_2, ObjectID.ELEMENTAL_WORKSHOP_BOX_5,
		ObjectID.ELEMENTAL_WORKSHOP_BOX_7, ObjectID.ELEM_CRATE_2,
		ObjectID.ELEMENTAL_WORKSHOP_2_BOX_2, ObjectID.ELEMENTAL_WORKSHOP_2_BOX_5,
		ObjectID.ELEMENTAL_WORKSHOP_2_BOX_7),

	/** 2005 def 2071 "Crate", mesh 2143, intact in the live cache. */
	CLASSIC_CRATE_2143(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{2143}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GROCERYCRATE, ObjectID.BANANACRATE, ObjectID.SARIM_CRATE2, ObjectID.ELID_CRATE,
		ObjectID.CABBAGE_CRATE, ObjectID.LANDS_END_HUNTER_CRATE, 41856, 50870, 59982),

	/** 2005 def 2949 "Dead Yommi", mesh 1637. */
	CLASSIC_DEAD_YOMMI_1637(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1637}, 0, 0, -1, Turn.NONE,
		new short[]{6315, 8497}, new short[]{11045, 11045},
		ObjectID.YOMMITREE_ADULT_DEAD),

	/** 2005 def 349 "Drawers", mesh 1145. */
	CLASSIC_DRAWERS_1145(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1145}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS1OPEN),

	/** 2005 def 5397 "Figurehead", mesh 5290. */
	CLASSIC_FIGUREHEAD_5290(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{5290}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.AHOY_GHOSTSHIPFRONTMAST_SUPPORT_BUST),

	/** 2005 def 1782 "Flour bin", mesh 1373. */
	CLASSIC_FLOUR_BIN_1373(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1373}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MILLBASE_FLOUR),

	/** 2005 def 40 "Food trough", mesh 1540. */
	CLASSIC_FOOD_TROUGH_1540(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1540}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CTFOODTROUGH, ObjectID.FOODTROUGH),

	/** 2005 def 3820 "Food Trough", mesh 1540. */
	CLASSIC_FOOD_TROUGH_1540_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1540}, 0, 0, -1, Turn.NONE,
		new short[]{3998, 61}, new short[]{5532, 5173},
		ObjectID.EADGAR_KITCHEN_FOODTROUGH),

	/** 2005 def 879 "Fountain", mesh 1497. */
	CLASSIC_FOUNTAIN_1497(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1497}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.FOUNTAIN, ObjectID.WITCHFOUNTAIN),

	/** 2005 def 880 "Fountain", mesh 1497. */
	CLASSIC_FOUNTAIN_1497_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1497}, 0, 0, -1, Turn.NONE,
		new short[]{28, 61}, new short[]{8103, 9129},
		ObjectID.GOLDFOUNTAIN),

	/** 2005 def 649 "Gallows", mesh 1498. */
	CLASSIC_GALLOWS_1498(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1498}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GALLOWS),

	/** 2005 def 1778 "Millstones", mesh 1378, intact in the live cache. */
	CLASSIC_MILLSTONES_1378(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1378}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MILL),

	/** 2005 def 1014 "Shelves", mesh 1150. */
	CLASSIC_SHELVES_1150(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1150}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.COOKINGSHELVESEMPTY),

	/** 2005 def 1010 "Shelves", mesh 1225. */
	CLASSIC_SHELVES_1225(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1225}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BARSHELF_EMPTY),

	/** 2005 def 1034 "Signpost", mesh 1402. */
	CLASSIC_SIGNPOST_1402(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1402}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SIGNPOST2, ObjectID.VAROCK1_SIGNPOST, ObjectID.DRAYNOR1_SIGNPOST,
		ObjectID.DRAYNOR2_SIGNPOST, ObjectID.JUNCTION3_SIGNPOST, ObjectID.DIGSIGNTRAIN,
		ObjectID.DIGSIGN1, ObjectID.DIGSIGN2, ObjectID.DIGSIGN3, ObjectID.DIGSIGNPRIVATE,
		ObjectID.GRIM_SIGNPOST, ObjectID._100_ILM_SIGNPOST),

	/** 2005 def 3681 "Signpost", mesh 1402. */
	CLASSIC_SIGNPOST_1402_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1402}, 40, 40, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEATH_BURTHOROPESIGNPOST),

	/** 2005 def 4066 "Signpost", mesh 1402. */
	CLASSIC_SIGNPOST_1402_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1402}, 0, 0, -1, Turn.NONE,
		new short[]{6744, 29117}, new short[]{7838, 916},
		ObjectID.MORTTON_SIGNPOST, ObjectID.ZOGRE_SIGNPOST),

	/** 2005 def 4126 "Silver Chest", mesh 1249. */
	CLASSIC_SILVER_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 61, 926},
		ObjectID.SHADECHEST_SILVER_BLOODRED),

	/** 2005 def 4127 "Silver Chest", mesh 1249. */
	CLASSIC_SILVER_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 61, 7070},
		ObjectID.SHADECHEST_SILVER_BROWN),

	/** 2005 def 4128 "Silver Chest", mesh 1249. */
	CLASSIC_SILVER_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 61, 960},
		ObjectID.SHADECHEST_SILVER_CRIMSON),

	/** 2005 def 4129 "Silver Chest", mesh 1249. */
	CLASSIC_SILVER_CHEST_1249_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 61, 8},
		ObjectID.SHADECHEST_SILVER_BLACK),

	/** 2005 def 4130 "Silver Chest", mesh 1249. */
	CLASSIC_SILVER_CHEST_1249_5(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 41, 11171}, new short[]{16, 61, -13418},
		ObjectID.SHADECHEST_SILVER_PURPLE),

	/** 2005 def 873 "Sink", mesh 1182. */
	CLASSIC_SINK_1182(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1182}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SINK),

	/** 2005 def 874 "Sink", mesh 1182. */
	CLASSIC_SINK_1182_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1182}, 0, 0, -1, Turn.NONE,
		new short[]{22}, new short[]{16},
		ObjectID.SINK2, 34943),

	/** 2005 def 4063 "Sink", mesh 1182. */
	CLASSIC_SINK_1182_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1182}, 0, 0, -1, Turn.NONE,
		new short[]{22, 103, 90, 1, 960, -21568}, new short[]{16, 6439, 5537, 0, -4817, -25299},
		ObjectID.MORTTON_SINK),

	/** 2005 def 2375 "Specimen tray", mesh 1504, intact in the live cache. */
	CLASSIC_SPECIMEN_TRAY_1504(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1504}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SPECIMEN_TRAY),

	/** 2005 def 2006 "Statue of Glarial", mesh 1523, intact in the live cache. */
	CLASSIC_STATUE_OF_GLARIAL_1523(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1523}, 0, 0, -1, Turn.NONE,
		new short[]{61, 10363}, new short[]{-22483, 6587},
		ObjectID.STATUE_QUEEN_WATERFALL_QUEST),

	/** 2005 def 4116 "Steel Chest", mesh 1249. */
	CLASSIC_STEEL_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 11171}, new short[]{16, 926},
		ObjectID.SHADECHEST_STEEL_BLOODRED),

	/** 2005 def 4117 "Steel Chest", mesh 1249. */
	CLASSIC_STEEL_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 11171}, new short[]{16, 7070},
		ObjectID.SHADECHEST_STEEL_BROWN),

	/** 2005 def 4118 "Steel Chest", mesh 1249. */
	CLASSIC_STEEL_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 11171}, new short[]{16, 960},
		ObjectID.SHADECHEST_STEEL_CRIMSON),

	/** 2005 def 4119 "Steel Chest", mesh 1249. */
	CLASSIC_STEEL_CHEST_1249_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 11171}, new short[]{16, 8},
		ObjectID.SHADECHEST_STEEL_BLACK),

	/** 2005 def 4120 "Steel Chest", mesh 1249. */
	CLASSIC_STEEL_CHEST_1249_5(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{22, 11171}, new short[]{16, -13418},
		ObjectID.SHADECHEST_STEEL_PURPLE),

	/** 2005 def 601 "Table", mesh 1195. */
	CLASSIC_TABLE_1195(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1195}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TABLE2),

	/** 2005 def 604 "Table", mesh 1199. */
	CLASSIC_TABLE_1199(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1199}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TABLE4),

	/** 2005 def 605 "Table", mesh 1200. */
	CLASSIC_TABLE_1200(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1200}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TABLE5),

	/** 2005 def 594 "Table", mesh 1213. */
	CLASSIC_TABLE_1213(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1213}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BIGTABLE, ObjectID.TWOCATS_TABLE_BARE, ObjectID.MYQ3_LABORATORY_TABLE),

	/** 2005 def 595 "Table", mesh 1213. */
	CLASSIC_TABLE_1213_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1213}, 0, 0, -1, Turn.NONE,
		new short[]{5, 22}, new short[]{16, 16},
		ObjectID.BIGTABLE2),

	/** 2005 def 602 "Table", mesh 1289. */
	CLASSIC_TABLE_1289(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1289}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TABLE),

	/** 2005 def 616 "Table", mesh 1945. */
	CLASSIC_TABLE_1945(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1945}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SPOOKYTABLE),

	/** 2005 def 4652 "Table", mesh 4599. */
	CLASSIC_TABLE_4599(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4599}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BOARDGAMES_TABLE_DRAUGHTS),

	/** 2005 def 829 "Target", mesh 1451. */
	CLASSIC_TARGET_1451(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1451}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TARGET, ObjectID.RANGING_TARGET),

	/** 2005 def 2230 "Travel cart", mesh 1480. */
	CLASSIC_TRAVEL_CART_1480(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1480}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BRIMHAVENCART, ObjectID.SHILOCART),

	/** 2005 def 2044 "Trough", mesh 1540. */
	CLASSIC_TROUGH_1540(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1540}, 0, 0, -1, Turn.NONE,
		new short[]{3998, 61}, new short[]{2452, 33},
		ObjectID.W_ARDOUGNEFOODTROUGH),

	/** 2005 def 3421 "Unnamed", mesh 338. */
	CLASSIC_UNNAMED_338(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{338}, 20, 0, -1, Turn.NONE,
		new short[]{5429, 61}, new short[]{6682, 7566},
		ObjectID.ELEMENTAL_FLOORPIPE_FLOAT),

	/** 2005 def 3420 "Unnamed", mesh 350. */
	CLASSIC_UNNAMED_350(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{350}, 20, 0, -1, Turn.NONE,
		new short[]{5429, 61}, new short[]{6682, 7566},
		ObjectID.ELEMENTAL_PIPING_CORNER),

	/** 2005 def 3369 "Unnamed", mesh 1145. */
	CLASSIC_UNNAMED_1145(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1145}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS1OPEN_INACTIVE),

	/** 2005 def 1784 "Unnamed", mesh 1380, intact in the live cache. */
	CLASSIC_UNNAMED_1380(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1380}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MILLTOP2),

	/** 2005 def 2021 "Unnamed", mesh 1716. */
	CLASSIC_UNNAMED_1716(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{7054, 6028}, new short[]{5388, 5388},
		ObjectID.OVERHANGING_TREE2_WATERFALL_QUEST),

	/** 2005 def 5036 "Unnamed", mesh 1716. */
	CLASSIC_UNNAMED_1716_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{7054}, new short[]{5235},
		ObjectID.TROLL_ROMANCE_TREENOBLOCK),

	/** 2005 def 281 "Unnamed", mesh 1845, intact in the live cache. */
	CLASSIC_UNNAMED_1845(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1845}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_BROKEN),

	/** 2005 def 234 "Unnamed", mesh 1846, intact in the live cache. */
	CLASSIC_UNNAMED_1846(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1846}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL),

	/** 2005 def 243 "Unnamed", mesh 1849, intact in the live cache. */
	CLASSIC_UNNAMED_1849(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1849}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_PORTHOLE),

	/** 2005 def 238 "Unnamed", mesh 1850, intact in the live cache. */
	CLASSIC_UNNAMED_1850(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1850}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_DIAG),

	/** 2005 def 286 "Unnamed", mesh 1857, intact in the live cache. */
	CLASSIC_UNNAMED_1857(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1857}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_DAMAGED_PORTHOLE),

	/** 2005 def 253 "Unnamed", mesh 1861, intact in the live cache. */
	CLASSIC_UNNAMED_1861(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1861}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.STERN),

	/** 2005 def 235 "Unnamed", mesh 1864, intact in the live cache. */
	CLASSIC_UNNAMED_1864(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1864}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_FILLEDL),

	/** 2005 def 236 "Unnamed", mesh 1864. */
	CLASSIC_UNNAMED_1864_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1864}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_FILLEDR),

	/** 2005 def 240 "Unnamed", mesh 1867, intact in the live cache. */
	CLASSIC_UNNAMED_1867(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1867}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_FILLER),

	/** 2005 def 237 "Unnamed", mesh 1874, intact in the live cache. */
	CLASSIC_UNNAMED_1874(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1874}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIP_FULLWALL),

	/** 2005 def 285 "Unnamed", mesh 1879, intact in the live cache. */
	CLASSIC_UNNAMED_1879(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1879}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_DAMAGED_MID),

	/** 2005 def 257 "Unnamed", mesh 1888, intact in the live cache. */
	CLASSIC_UNNAMED_1888(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1888}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.FRONTMAST_SUPPORTL),

	/** 2005 def 258 "Unnamed", mesh 1888. */
	CLASSIC_UNNAMED_1888_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1888}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.FRONTMAST_SUPPORTR),

	/** 2005 def 295 "Unnamed", mesh 1895, intact in the live cache. */
	CLASSIC_UNNAMED_1895(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1895}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIP_LADDER_NOCLIMB),

	/** 2005 def 283 "Unnamed", mesh 1903, intact in the live cache. */
	CLASSIC_UNNAMED_1903(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1903}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_DAMAGED_L),

	/** 2005 def 284 "Unnamed", mesh 1903. */
	CLASSIC_UNNAMED_1903_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1903}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.SHIPHULL_DAMAGED_R),

	/** 2005 def 4939 "Unnamed", mesh 4898. */
	CLASSIC_UNNAMED_4898(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4898}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{6689}, new short[]{7851},
		ObjectID.LIFT_BACK_L),

	/** 2005 def 4941 "Unnamed", mesh 4898. */
	CLASSIC_UNNAMED_4898_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4898}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.LIFT_BACK_R),

	/** 2005 def 4920 "Cart tunnel", mesh 4887, intact in the live cache. */
	CLASSIC_CART_TUNNEL_4887(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4887}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.HAUNTEDMINE_SECONDARY_ENTRANCE_INSIDE, ObjectID.HAUNTEDMINE_BACK_ENTRANCE1_INSIDE,
		ObjectID.LOTR_BACK_ENTRANCE1_INSIDE, ObjectID.HAUNTEDMINE_CRYSTALSHORTCUT_ENTRANCE),

	/** 2005 def 2804 "Cave entrance", mesh 731, intact in the live cache. */
	CLASSIC_CAVE_ENTRANCE_731(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{731}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHAMANENTRANCE, ObjectID.SKAVID_CAVE1, ObjectID.SKAVID_CAVE2,
		ObjectID.SKAVID_CAVE3, ObjectID.SKAVID_CAVE4, ObjectID.SKAVID_CAVE5, ObjectID.SKAVID_CAVE6,
		ObjectID.ENCLAVECAVE),

	/** 2005 def 2589 "Hole", mesh 1845, intact in the live cache. */
	CLASSIC_HOLE_1845(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1845}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHOLE),

	/** 2005 def 4648 "Ladder", mesh 1203. */
	CLASSIC_LADDER_1203(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1203}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BOARDGAMES_LADDERDOWN, ObjectID.FAVOUR_SEER_LADDERTOP, ObjectID.VC_LADDERTOP,
		ObjectID.BOARDGAMES_RUNEVERSI_LADDERDOWN_EXPERIENCED,
		ObjectID.BOARDGAMES_RUNESQUARES_LADDERDOWN_EXPERIENCED, ObjectID.LADDERTOP,
		ObjectID.LADDERTOP_DIRECTIONAL, ObjectID.DRAGONSLAYER_MELZAR_EXIT_LADDERTOP, 53348, 56229),

	/** 2005 def 132 "Ladder", mesh 1208. */
	CLASSIC_LADDER_1208(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1208}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PUZZLE_LADDER, ObjectID.PHOENIXLADDER, ObjectID.WATCHLADDERUP,
		ObjectID.TOWERLADDER, ObjectID.HAUNTEDMINE_LADDER, ObjectID.HAUNTEDMINE_LADDER_1W,
		ObjectID.HAUNTEDMINE_LADDER_1NE),

	/** 2005 def 2797 "Ladder", mesh 1231, intact in the live cache. */
	CLASSIC_LADDER_1231(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1231}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WATCHLADDERDOWN, ObjectID.HAUNTEDMINE_LADDERTOP,
		ObjectID.HAUNTEDMINE_LADDERTOP_1E, ObjectID.HAUNTEDMINE_LADDERTOP_1SW),

	/** 2005 def 2592 "Ladder", mesh 1895, intact in the live cache. */
	CLASSIC_LADDER_1895(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1895}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAGONSHIPLADDER, 58027),

	/** 2005 def 287 "Ladder", mesh 1909, intact in the live cache. */
	CLASSIC_LADDER_1909(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1909}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIP_LADDERTOP_NOCLIMB, ObjectID.DRAGONSHIPLADDERTOP,
		ObjectID.MYARM_SHIPLADDERTOP),

	/** 2005 def 3406 "Lever", mesh 1774. */
	CLASSIC_LEVER_1774(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1774}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ELEMENTAL_WORKSHOP_WATER_LEVER, ObjectID.ELEMENTAL_WORKSHOP_AIR_LEVER),

	/** 2005 def 881 "Manhole", mesh 1507. */
	CLASSIC_MANHOLE_1507(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1507}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MANHOLECLOSED, ObjectID.PISCQUEST_MANHOLE_CLOSED),

	/** 2005 def 272 "Ship's ladder", mesh 1895, intact in the live cache. */
	CLASSIC_SHIP_S_LADDER_1895(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1895}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIP_LADDER),

	/** 2005 def 273 "Ship's ladder", mesh 1909, intact in the live cache. */
	CLASSIC_SHIP_S_LADDER_1909(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1909}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIP_LADDERTOP),

	/** 2005 def 3416 "Staircase", mesh 1237, intact in the live cache. */
	CLASSIC_STAIRCASE_1237(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1237}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ELEMENTAL_WORKSHOP_SPIRALSTAIRS, 62255),

	/** 2005 def 56 "Stairs", mesh 1176. */
	CLASSIC_STAIRS_1176(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1176}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TUNNELSTAIRS2),

	/** 2005 def 57 "Stairs", mesh 1268, intact in the live cache. */
	CLASSIC_STAIRS_1268(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1268}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TUNNELSTAIRSTOP2),

	/** 2005 def 4923 "Stairs", mesh 4878, intact in the live cache. */
	CLASSIC_STAIRS_4878(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4878}, 0, 0, -1, Turn.NONE,
		new short[]{6689, 6932}, new short[]{7851, 6689},
		ObjectID.HAUNTEDMINE_MAIN_ENTRANCE_INSIDE, ObjectID.LOTR_MAIN_ENTRANCE_INSIDE),

	/** 2005 def 4973 "Stairs", mesh 4878, intact in the live cache. */
	CLASSIC_STAIRS_4878_2(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4878}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.HAUNTEDMINE_LIGHT_STAIRS_BOTTOM),

	/** 2005 def 2078 "Banana Tree", mesh 1630, intact in the live cache. */
	CLASSIC_BANANA_TREE_1630(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1630}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BANANATREEEMPTY),

	/** 2005 def 2362 "Brick", mesh 1399, intact in the live cache. */
	CLASSIC_BRICK_1399(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1399}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DIGBLASTBRICK),

	/** 2005 def 1162 "Bullrushes", mesh 1674, intact in the live cache. */
	CLASSIC_BULLRUSHES_1674(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1674}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BULLRUSHES),

	/** 2005 def 1161 "cabbage", mesh 2739. */
	CLASSIC_CABBAGE_2739(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2739}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABBAGE, ObjectID.BRAIN_FARM_CABBAGE),

	/** 2005 def 1184 "Creeping plant", mesh 1617. */
	CLASSIC_CREEPING_PLANT_1617(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1617}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.JUNGLE1, ObjectID.MM_JUNGLE_PLANT_MISC1, 56947),

	/** 2005 def 1186 "Curling plant", mesh 1617. */
	CLASSIC_CURLING_PLANT_1617(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1617}, 0, 0, -1, Turn.NONE,
		new short[]{17304}, new short[]{22449},
		ObjectID.GREENER_JUNGLE1),

	/** 2005 def 1287 "Dead tree", mesh 1621. */
	CLASSIC_DEAD_TREE_1621(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1621}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE2_WEB_R),

	/** 2005 def 1288 "Dead tree", mesh 1621. */
	CLASSIC_DEAD_TREE_1621_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1621}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE2_WEB_L),

	/** 2005 def 1283 "Dead tree", mesh 1626, intact in the live cache. */
	CLASSIC_DEAD_TREE_1626(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1626}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE1_LARGE),

	/** 2005 def 1282 "Dead tree", mesh 1715. */
	CLASSIC_DEAD_TREE_1715(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1715}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE1, ObjectID.MDAUGHTER_IMPASSABLE_TREE, 34933, 40950),

	/** 2005 def 1285 "Dead tree", mesh 1715. */
	CLASSIC_DEAD_TREE_1715_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1715}, 0, 0, -1, Turn.NONE,
		new short[]{5388}, new short[]{6814},
		ObjectID.LIGHTDEADTREE1),

	/** 2005 def 1286 "Dead tree", mesh 1716. */
	CLASSIC_DEAD_TREE_1716(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE2, 34934),

	/** 2005 def 1289 "Dead tree", mesh 1716. */
	CLASSIC_DEAD_TREE_1716_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{7054, 6028}, new short[]{5388, 5388},
		ObjectID.DEADTREE2_DARK, ObjectID.OVERHANGING_TREE1_WATERFALL_QUEST,
		ObjectID.MDAUGHTER_IMPASSABLE_TREE2, ObjectID.MDAUGHTER_PASSABLE_TREE,
		ObjectID.MISTMYST_TREE, 34935, 40951),

	/** 2005 def 1291 "Dead tree", mesh 1716. */
	CLASSIC_DEAD_TREE_1716_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{7054}, new short[]{5235},
		ObjectID.DEADTREE2_SNOWY),

	/** 2005 def 1365 "Dead tree", mesh 1716. */
	CLASSIC_DEAD_TREE_1716_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1716}, 0, 0, -1, Turn.NONE,
		new short[]{7054, 6028}, new short[]{21646, 21646},
		ObjectID.DEADTREE2_SWAMP),

	/** 2005 def 1299 "Fern", mesh 1653. */
	CLASSIC_FERN_1653(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1653}, 40, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.FERN1, 53158),

	/** 2005 def 1300 "Fern", mesh 1655. */
	CLASSIC_FERN_1655(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1655}, 40, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.FERN2),

	/** 2005 def 1322 "Hollow tree", mesh 1583. */
	CLASSIC_HOLLOW_TREE_1583(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1583}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.HOLLOWTREE),

	/** 2005 def 1401 "Jungle plant", mesh 1678, intact in the live cache. */
	CLASSIC_JUNGLE_PLANT_1678(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1678}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.JUNGLEPLANT2, ObjectID.MM_JUNGLEPLANT2),

	/** 2005 def 2889 "Jungle Tree", mesh 1701. */
	CLASSIC_JUNGLE_TREE_1701(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1701}, 40, 0, -1, Turn.NONE,
		new short[]{61, 49, 41}, new short[]{16916, 13840, 4626},
		ObjectID.KHARAZI_JUNGLE_TREE1, ObjectID.MM_BUSH_KHARAZI_JUNGLE_TREE1),

	/** 2005 def 4820 "Jungle Tree", mesh 1702. */
	CLASSIC_JUNGLE_TREE_1702(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1702}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MM_BUSH_KHARAZI_JUNGLE_TREE2),

	/** 2005 def 1302 "Leafy tree", mesh 1702. */
	CLASSIC_LEAFY_TREE_1702(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1702}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.JUNGLETREE2),

	/** 2005 def 309 "Log pile", mesh 1468. */
	CLASSIC_LOG_PILE_1468(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1468}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.LOGPILE),

	/** 2005 def 4674 "Maple tree", mesh 1591. */
	CLASSIC_MAPLE_TREE_1591(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1591}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MISC_DUMMY_MAPLETREE, ObjectID.MAPLETREE),

	/** 2005 def 3366 "Onion", mesh 2750. */
	CLASSIC_ONION_2750(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2750}, 0, 0, -1, Turn.NONE,
		new short[]{7283}, new short[]{4552},
		ObjectID.ONION),

	/** 2005 def 1391 "Plant", mesh 1641. */
	CLASSIC_PLANT_1641(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1641}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PLANT1, 50094, 50095),

	/** 2005 def 1392 "Plant", mesh 1642. */
	CLASSIC_PLANT_1642(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1642}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PLANT2, 63325),

	/** 2005 def 5331 "Plant", mesh 1642. */
	CLASSIC_PLANT_1642_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1642}, 40, 0, -1, Turn.NONE,
		new short[]{61, 49, 41, 37, 33}, new short[]{14742, 14866, 10768, 11144, 11140},
		ObjectID.AHOY_PLANT_1, 57793, 58453, 58454),

	/** 2005 def 1393 "Plant", mesh 1643. */
	CLASSIC_PLANT_1643(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1643}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PLANT3, ObjectID.HUNTING_TRAIL_CLUE3_0, ObjectID.HUNTING_TRAIL_CLUE3_4,
		ObjectID.HUNTING_TRAIL_CLUE3_8, ObjectID.HUNTING_TRAIL_CLUE4_0,
		ObjectID.HUNTING_TRAIL_CLUE4_4, ObjectID.HUNTING_TRAIL_CLUE1_0,
		ObjectID.HUNTING_TRAIL_CLUE1_4, ObjectID.HUNTING_TRAIL_CLUE1_8,
		ObjectID.HUNTING_TRAIL_CLUE1_12, ObjectID.HUNTING_TRAIL_CLUE2_0,
		ObjectID.HUNTING_TRAIL_CLUE2_4, ObjectID.HUNTING_TRAIL_CLUE2_8,
		ObjectID.HUNTING_TRAIL_CLUE2_12, 33587, 33588),

	/** 2005 def 5332 "Plant", mesh 1643. */
	CLASSIC_PLANT_1643_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1643}, 40, 0, -1, Turn.NONE,
		new short[]{61, 49, 24, 41, 37, 33}, new short[]{14742, 14866, 14866, 10768, 11144, 11140},
		ObjectID.AHOY_PLANT_2),

	/** 2005 def 1394 "Plant", mesh 1645. */
	CLASSIC_PLANT_1645(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1645}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PLANT4),

	/** 2005 def 5333 "Plant", mesh 1645. */
	CLASSIC_PLANT_1645_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1645}, 40, 0, -1, Turn.NONE,
		new short[]{61, 49, 41}, new short[]{14742, 14866, 11144},
		ObjectID.AHOY_PLANT_3, 57792, 58450, 58451),

	/** 2005 def 312 "Potato", mesh 1698. */
	CLASSIC_POTATO_1698(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1698}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.POTATO),

	/** 2005 def 1174 "Thistle", mesh 1724. */
	CLASSIC_THISTLE_1724(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1724}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.THISTLE),

	/** 2005 def 1301 "Tree", mesh 1701. */
	CLASSIC_TREE_1701(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1701}, 40, 0, -1, Turn.NONE,
		new short[]{61, 49, 41}, new short[]{16916, 13840, 4626},
		ObjectID.JUNGLETREE1, 53188),

	/** 2005 def 1303 "Tree", mesh 1701. */
	CLASSIC_TREE_1701_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1701}, 0, 0, -1, Turn.NONE,
		new short[]{61, 49, 41}, new short[]{15799, 15923, 6583},
		ObjectID.JUNGLETREE1_KARAMJA, ObjectID.DRAGON_SLAYER_QIP_JUNGLE_TREE_BURNT),

	/** 2005 def 1304 "Tree", mesh 1702. */
	CLASSIC_TREE_1702(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1702}, 0, 0, -1, Turn.NONE,
		new short[]{4626}, new short[]{6699},
		ObjectID.JUNGLETREE2_KARAMJA),

	/** 2005 def 1347 "Tree stump", mesh 1629. */
	CLASSIC_TREE_STUMP_1629(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1629}, 0, 0, -1, Turn.NONE,
		new short[]{6674}, new short[]{5388},
		ObjectID.DEADTREE1_LARGE_STUMP),

	/** 2005 def 1351 "Tree stump", mesh 1685. */
	CLASSIC_TREE_STUMP_1685(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1685}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE2_STUMP),

	/** 2005 def 1352 "Tree stump", mesh 1685. */
	CLASSIC_TREE_STUMP_1685_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1685}, 0, 0, -1, Turn.NONE,
		new short[]{7054, 6028}, new short[]{21646, 21646},
		ObjectID.DEADTREE2_STUMP_SWAMP),

	/** 2005 def 1353 "Tree stump", mesh 1685. */
	CLASSIC_TREE_STUMP_1685_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1685}, 0, 0, -1, Turn.NONE,
		new short[]{7054, 6028}, new short[]{5388, 5388},
		ObjectID.DEADTREE2_STUMP_DARK),

	/** 2005 def 1342 "Tree stump", mesh 1695. */
	CLASSIC_TREE_STUMP_1695(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1695}, 0, 0, -1, Turn.NONE,
		new short[]{5388}, new short[]{3470},
		ObjectID.TREESTUMP2, ObjectID.MAX_TREESTUMP),

	/** 2005 def 1343 "Tree stump", mesh 1695. */
	CLASSIC_TREE_STUMP_1695_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1695}, 0, 0, -1, Turn.NONE,
		new short[]{5388}, new short[]{5029},
		ObjectID.TREESTUMP2_LIGHT),

	/** 2005 def 1344 "Tree stump", mesh 1695. */
	CLASSIC_TREE_STUMP_1695_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1695}, 0, 0, -1, Turn.NONE,
		new short[]{5388}, new short[]{5786},
		ObjectID.TREESTUMP2_GREEN),

	/** 2005 def 4329 "Tree stump", mesh 1695. */
	CLASSIC_TREE_STUMP_1695_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1695}, 0, 0, -1, Turn.NONE,
		new short[]{5388}, new short[]{5404},
		ObjectID.VIKING_TREESTUMP2),

	/** 2005 def 2786 "City gate", mesh 1509, intact in the live cache. */
	CLASSIC_CITY_GATE_1509_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.OGREGUARDGATE1, ObjectID.OGREGUARDGATE2),

	/** 2005 def 2786 "City gate", mesh 1509. */
	CLASSIC_CITY_GATE_1509_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.OGREGUARDGATE1_OPEN, ObjectID.OGREGUARDGATE1RIGHT_OPEN,
		ObjectID.OGREGUARDGATE2_OPEN, ObjectID.OGREGUARDGATE2RIGHT_OPEN),

	/** 2005 def 2787 "City gate", mesh 1509. */
	CLASSIC_CITY_GATE_1509_WALL_3(Source.BUNDLE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.OGREGUARDGATE1RIGHT, ObjectID.OGREGUARDGATE2RIGHT),

	/** 2005 def 3 "Door", mesh 576, intact in the live cache. */
	CLASSIC_DOOR_576_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{0, 4762},
		ObjectID.MCANNONDOOR, ObjectID.MCANNONDOOR1, ObjectID.FIGHTARENA_DOOR1,
		ObjectID.FIGHTARENA_DOOR2, ObjectID.IKOV_TRAPLEVERDOOR, ObjectID.IKOV_FIREWARRIORDOOR,
		ObjectID.IKOV_SHINYKEYDOOR, ObjectID.POORDOOR, ObjectID.LOCKEDDOOR1, ObjectID.MEMBERDOOR,
		ObjectID.POORDOOROPEN_PERM, ObjectID.MOURNERSTEWDOORUP, ObjectID.MOURNERSTEWDOORUPOPEN,
		ObjectID.MOURNERSTEWDOOR, ObjectID.MOURNERSTEWDOOROPEN, ObjectID.ELENADOOR2,
		ObjectID.KHAZARD_STRONGHOLD_DOOR, ObjectID.BKFORTRESSDOOR2, ObjectID.ELENAGATESHUT,
		ObjectID.ELENAGATEOPEN, ObjectID.BRAVEKDOORSHUT, ObjectID.BRAVEKDOOROPEN,
		ObjectID.REHNISONDOORSHUT, ObjectID.REHNISONDOOROPEN, ObjectID.WITCHSHEDDOOR,
		ObjectID.CAVEWITCH_DOOR, ObjectID.WITCHDOOR, ObjectID.DEATH_SHERPA_DOOR,
		ObjectID.DEATH_SHERPA_BACKDOOR, ObjectID.CASTLEWARS_ZAMORAK_SIDEDOOR,
		ObjectID.CASTLEWARS_ZAMORAK_SIDEDOOR_OPEN, ObjectID.HAUNTEDMINE_BOSS_DOOR,
		ObjectID.ROGUESDEN_GALLERY_DOOR, ObjectID.ROGUESDEN_GALLERY_DOOR_INACTIVE,
		ObjectID.ROGUESDEN_DOOR_TO_PUB, ObjectID.ROGUESDEN_DOOR_TO_PUB_OPEN,
		ObjectID.MOURNER_HIDEOUT_DOOR1, ObjectID.MOURNER_HIDEOUT_DOOR2,
		ObjectID.MOURNER_HIDEOUT_DOOR4, ObjectID.MOURNER_HIDEOUT_DOOR1_OPEN,
		ObjectID.MOURNER_HIDEOUT_DOOR2_OPEN, ObjectID.MOURNER_HIDEOUT_DOOR4_OPEN,
		ObjectID.MOURNING_POORDOOR, ObjectID.MOURNING_POORDOOROPEN, ObjectID.NEWBIE_DOOR1,
		ObjectID.NEWBIE_DOOR2, ObjectID.NEWBIE_DOOR3, ObjectID.NEWBIE_DOOR4, ObjectID.NEWBIE_DOOR6,
		ObjectID.NEWBIE_DOOR7, ObjectID.NEWBIE_DOOR8, ObjectID.NEWBIE_DOOR9, ObjectID.PICKLOCK1,
		ObjectID.PICKLOCK2, ObjectID.PICKLOCK4, ObjectID.PICKLOCK6, ObjectID.TOOLLOCK3,
		ObjectID.TOOLLOCK5, ObjectID.DTTD_HAM_DOOR, ObjectID.TUT2_SURVIVAL_ENTRY,
		ObjectID.TUT2_NAV_ENTRY, ObjectID.MGUILD_DOOR, ObjectID.MGUILD_DOOR_INNER1,
		ObjectID.MGUILD_DOOR_INNER2, 34927, 34929, 34932, 35932, 35934, 37940, 37941, 37961, 40178,
		40325, 46563, 54053, 63347),

	/** 2005 def 3 "Door", mesh 576. */
	CLASSIC_DOOR_576_DIAGONAL_WALL_2(Source.BUNDLE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{2, 24}, new short[]{0, 4762},
		56376, 56377),

	/** 2005 def 24 "Door", mesh 576, intact in the live cache. */
	CLASSIC_DOOR_576_DIAGONAL_WALL_3(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.MERLINWORKSHOP, ObjectID.JEWELLERSDOOR, ObjectID.BRASSKEYDOOR, ObjectID.WYDINDOOR,
		ObjectID.BLACKARMDOOR, ObjectID.FAMCREST_DOORH2, ObjectID.FAMCREST_DOORH2I2,
		ObjectID.FAMCREST_DOORG2H1, ObjectID.FAMCREST_DOORI2H1, ObjectID.FAMCREST_DOORH2G1,
		ObjectID.MELZARDOOR, ObjectID.PETE_TREASUREDOOR, ObjectID.PETE_SIDEDOOR,
		ObjectID.GRUBORDOOR, ObjectID.GARVDOOR, ObjectID.HEROKITCHENDOOR, ObjectID.COMBODOOR,
		ObjectID.TRIBALTOTEMDOOR, ObjectID.DEATH_HAROLD_DOOR),

	/** 2005 def 102 "Door", mesh 576, intact in the live cache. */
	CLASSIC_DOOR_576_DIAGONAL_WALL_4(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{4, 4762},
		ObjectID.IKOV_LUCIENDOOR, ObjectID.POORDOOROPEN, ObjectID.CASTLEWARS_SARADOMIN_SIDEDOOR,
		ObjectID.CASTLEWARS_SARADOMIN_SIDEDOOR_OPEN, ObjectID.FAI_VARROCK_COOK_GUILD_DOOR,
		ObjectID.FAI_VARROCK_DOOR_OPEN, ObjectID.FAI_VARROCK_DOOR,
		ObjectID.FAI_VARROCK_BANK_LOCKED_DOOR, ObjectID.BLACKARMDOOR_OPEN, ObjectID.CHEFDOOR),

	/** 2005 def 3 "Door", mesh 634, intact in the live cache. */
	CLASSIC_DOOR_634_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{0, 4762},
		ObjectID.MCANNONDOOR, ObjectID.MCANNONDOOR1, ObjectID.FIGHTARENA_DOOR1,
		ObjectID.FIGHTARENA_DOOR2, ObjectID.IKOV_TRAPLEVERDOOR, ObjectID.IKOV_FIREWARRIORDOOR,
		ObjectID.IKOV_SHINYKEYDOOR, ObjectID.CLOSET_DOOR, ObjectID.HAUNTEDBACKDOOR,
		ObjectID.POORDOOR, ObjectID.LOCKEDDOOR1, ObjectID.MEMBERDOOR, ObjectID.POORDOOROPEN_PERM,
		ObjectID.MOURNERSTEWDOORUP, ObjectID.MOURNERSTEWDOORUPOPEN, ObjectID.MOURNERSTEWDOOR,
		ObjectID.MOURNERSTEWDOOROPEN, ObjectID.ELENADOOR2, ObjectID.SLAYERTOWER_DOOR_OPEN,
		ObjectID.KHAZARD_STRONGHOLD_DOOR, ObjectID.BKFORTRESSDOOR2, ObjectID.ZANARISDOOR,
		ObjectID.ELENAGATESHUT, ObjectID.ELENAGATEOPEN, ObjectID.BRAVEKDOORSHUT,
		ObjectID.BRAVEKDOOROPEN, ObjectID.REHNISONDOORSHUT, ObjectID.REHNISONDOOROPEN,
		ObjectID.WITCHSHEDDOOR, ObjectID.CAVEWITCH_DOOR, ObjectID.WITCHDOOR,
		ObjectID.DEATH_SHERPA_DOOR, ObjectID.DEATH_SHERPA_BACKDOOR,
		ObjectID.CASTLEWARS_ZAMORAK_SIDEDOOR, ObjectID.CASTLEWARS_ZAMORAK_SIDEDOOR_OPEN,
		ObjectID.HAUNTEDMINE_BOSS_DOOR, ObjectID.ROGUESDEN_GALLERY_DOOR,
		ObjectID.ROGUESDEN_GALLERY_DOOR_INACTIVE, ObjectID.ROGUESDEN_DOOR_TO_PUB,
		ObjectID.ROGUESDEN_DOOR_TO_PUB_OPEN, ObjectID.MOURNER_HIDEOUT_DOOR1,
		ObjectID.MOURNER_HIDEOUT_DOOR2, ObjectID.MOURNER_HIDEOUT_DOOR4,
		ObjectID.MOURNER_HIDEOUT_DOOR1_OPEN, ObjectID.MOURNER_HIDEOUT_DOOR2_OPEN,
		ObjectID.MOURNER_HIDEOUT_DOOR4_OPEN, ObjectID.MOURNING_POORDOOR,
		ObjectID.MOURNING_POORDOOROPEN, ObjectID.NEWBIE_DOOR1, ObjectID.NEWBIE_DOOR2,
		ObjectID.NEWBIE_DOOR3, ObjectID.NEWBIE_DOOR4, ObjectID.NEWBIE_DOOR6, ObjectID.NEWBIE_DOOR7,
		ObjectID.NEWBIE_DOOR8, ObjectID.NEWBIE_DOOR9, ObjectID.PICKLOCK1, ObjectID.PICKLOCK2,
		ObjectID.PICKLOCK4, ObjectID.PICKLOCK6, ObjectID.TOOLLOCK3, ObjectID.TOOLLOCK5,
		ObjectID.DTTD_HAM_DOOR, ObjectID.TUT2_SURVIVAL_ENTRY, ObjectID.TUT2_NAV_ENTRY,
		ObjectID.MGUILD_DOOR, ObjectID.MGUILD_DOOR_INNER1, ObjectID.MGUILD_DOOR_INNER2, 34927,
		34929, 34932, 35932, 35934, 37940, 37941, 37961, 40178, 40325, 46563, 54053, 63347),

	/** 2005 def 3 "Door", mesh 634. */
	CLASSIC_DOOR_634_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{2, 24}, new short[]{0, 4762},
		56376, 56377),

	/** 2005 def 22 "Door", mesh 634, intact in the live cache. */
	CLASSIC_DOOR_634_WALL_3(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.WHISTLEDOOR, ObjectID.MERLINWORKSHOP, ObjectID.JEWELLERSDOOR,
		ObjectID.BRASSKEYDOOR, ObjectID.CHAMPIONDOOR, ObjectID.WYDINDOOR, ObjectID.PHOENIXDOOR,
		ObjectID.PHOENIXDOOR2, ObjectID.BLACKARMDOOR, ObjectID.FAMCREST_DOORH2,
		ObjectID.FAMCREST_DOORH2I2, ObjectID.FAMCREST_DOORG2H1, ObjectID.FAMCREST_DOORI2H1,
		ObjectID.FAMCREST_DOORH2G1, ObjectID.MELZARDOOR, ObjectID.PETE_TREASUREDOOR,
		ObjectID.PETE_SIDEDOOR, ObjectID.GRUBORDOOR, ObjectID.GARVDOOR, ObjectID.HEROKITCHENDOOR,
		ObjectID.COMBODOOR, ObjectID.TRIBALTOTEMDOOR, ObjectID.WITCHHOUSEDOOR,
		ObjectID.WITCHBACKDOOR, ObjectID.DEATH_HAROLD_DOOR),

	/** 2005 def 102 "Door", mesh 634, intact in the live cache. */
	CLASSIC_DOOR_634_WALL_4(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{4, 4762},
		ObjectID.IKOV_LUCIENDOOR, ObjectID.POORDOOROPEN, ObjectID.CASTLEWARS_SARADOMIN_SIDEDOOR,
		ObjectID.CASTLEWARS_SARADOMIN_SIDEDOOR_OPEN, ObjectID.FAI_VARROCK_COOK_GUILD_DOOR,
		ObjectID.FAI_VARROCK_DOOR_OPEN, ObjectID.FAI_VARROCK_DOOR,
		ObjectID.FAI_VARROCK_BANK_LOCKED_DOOR, ObjectID.BLACKARMDOOR_OPEN, ObjectID.CHEFDOOR),

	/** 2005 def 2546 "Door", mesh 639. */
	CLASSIC_DOOR_639_WALL(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE,
		new short[]{2, 3, 7089}, new short[]{23, 16, 61},
		ObjectID.W_ARDOUGNEDOUBLEDOORL, ObjectID.W_ARDOUGNEDOUBLEDOORLOPEN, 35935, 37963),

	/** 2005 def 2546 "Door", mesh 639. */
	CLASSIC_DOOR_639_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{2, 3, 7089}, new short[]{23, 16, 61},
		35936, 37964),

	/** 2005 def 2548 "Door", mesh 639. */
	CLASSIC_DOOR_639_WALL_3(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{2, 3, 7089}, new short[]{23, 16, 61},
		ObjectID.W_ARDOUGNEDOUBLEDOORR, ObjectID.W_ARDOUGNEDOUBLEDOORROPEN),

	/** 2005 def 2624 "Door", mesh 639. */
	CLASSIC_DOOR_639_WALL_4(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.HERODOOR_L),

	/** 2005 def 2625 "Door", mesh 639. */
	CLASSIC_DOOR_639_WALL_5(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.HERODOOR_R),

	/** 2005 def 2068 "Fence", mesh 969. */
	CLASSIC_FENCE_969_WALL(Source.BUNDLE, Placement.WALL, new int[]{969}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MOURNERSTEWFENCE),

	/** 2005 def 2050 "Gate", mesh 966, intact in the live cache. */
	CLASSIC_GATE_966_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{966}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GUIDORGATELCLOSED, ObjectID.II_FENCEGATE_L, ObjectID.II_FENCEGATE_LC,
		ObjectID.FAI_VARROCK_GATE_L, ObjectID.FAI_VARROCK_GATE_LC, ObjectID.VM_FENCEGATE_L, 33155),

	/** 2005 def 52 "Gate", mesh 1509, intact in the live cache. */
	CLASSIC_GATE_1509_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MCGRUBORGATEL, ObjectID.UNDERGROUNDCELLGATEL, ObjectID.UNDERGROUNDNICEMINEL,
		ObjectID.WCGUILD_GATEL),

	/** 2005 def 52 "Gate", mesh 1509. */
	CLASSIC_GATE_1509_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.WCGUILD_GATER),

	/** 2005 def 53 "Gate", mesh 1509. */
	CLASSIC_GATE_1509_WALL_3(Source.BUNDLE, Placement.WALL, new int[]{1509}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.MCGRUBORGATER, ObjectID.UNDERGROUNDCELLGATER, ObjectID.UNDERGROUNDNICEMINER),

	/** 2005 def 1513 "Large door", mesh 616, intact in the live cache. */
	CLASSIC_LARGE_DOOR_616_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{616}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BANKDOOR_L),

	/** 2005 def 3743 "Large door", mesh 638, intact in the live cache. */
	CLASSIC_LARGE_DOOR_638_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{638}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.DEATH_CASTLEDOOR),

	/** 2005 def 71 "Large door", mesh 639. */
	CLASSIC_LARGE_DOOR_639_WALL(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.LEFAYEUNOPENABLEDOORL, ObjectID.INACLEFAYEUNOPENABLEDOORL, ObjectID.HAUNTEDDOORL,
		ObjectID.OPENBANKDOOR_L, ObjectID.CASTLEDOOR, ObjectID.CASTLEDOUBLEDOORL,
		ObjectID.OPENCASTLEDOUBLEDOORL, ObjectID.CASTLEWARS_SARADOMIN_MAINDOORL,
		ObjectID.CASTLEWARS_SARADOMIN_MAINDOORL_OPEN, ObjectID.CASTLEWARS_ZAMORAK_MAINDOORL,
		ObjectID.CASTLEWARS_ZAMORAK_MAINDOORL_OPEN, ObjectID.HAUNTEDMINE_REWARDDOOR_L,
		ObjectID.HUNDRED_LUMBRIDGE_DOUBLEDOORL, ObjectID.CASTLEWARS_DOUBLEDOORL, 46860),

	/** 2005 def 71 "Large door", mesh 639. */
	CLASSIC_LARGE_DOOR_639_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.CASTLEDOUBLEDOORR, ObjectID.OPENCASTLEDOUBLEDOORR,
		ObjectID.HUNDRED_LUMBRIDGE_DOUBLEDOORR, ObjectID.CASTLEWARS_DOUBLEDOORR, 46861),

	/** 2005 def 72 "Large door", mesh 639. */
	CLASSIC_LARGE_DOOR_639_WALL_3(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.LEFAYEUNOPENABLEDOORR, ObjectID.INACLEFAYEUNOPENABLEDOORR, ObjectID.HAUNTEDDOORR,
		ObjectID.CASTLEWARS_SARADOMIN_MAINDOORR, ObjectID.CASTLEWARS_SARADOMIN_MAINDOORR_OPEN,
		ObjectID.CASTLEWARS_ZAMORAK_MAINDOORR, ObjectID.CASTLEWARS_ZAMORAK_MAINDOORR_OPEN,
		ObjectID.HAUNTEDMINE_REWARDDOOR_R),

	/** 2005 def 3743 "Large door", mesh 678, intact in the live cache. */
	CLASSIC_LARGE_DOOR_678_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{678}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.DEATH_CASTLEDOOR),

	/** 2005 def 2407 "Magic door", mesh 576, intact in the live cache. */
	CLASSIC_MAGIC_DOOR_576_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.ZANARISMAGICDOOR),

	/** 2005 def 2407 "Magic door", mesh 634, intact in the live cache. */
	CLASSIC_MAGIC_DOOR_634_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.ZANARISMAGICDOOR),

	/** 2005 def 2675 "Mine door entrance", mesh 639. */
	CLASSIC_MINE_DOOR_ENTRANCE_639_WALL(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.THTTMINEENTRANCEL, ObjectID.THTTMINEEXITL),

	/** 2005 def 2676 "Mine door entrance", mesh 639. */
	CLASSIC_MINE_DOOR_ENTRANCE_639_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{639}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.THTTMINEENTRANCER, ObjectID.THTTMINEEXITR),

	/** 2005 def 4108 "Solid black door", mesh 4133, intact in the live cache. */
	CLASSIC_SOLID_BLACK_DOOR_4133_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{4133}, 0, 0, -1, Turn.NONE,
		new short[]{24, 12, 61}, new short[]{0, 0, 0},
		ObjectID.SHADELAIR_BLACKDOOR),

	/** 2005 def 4106 "Solid bronze door", mesh 4133, intact in the live cache. */
	CLASSIC_SOLID_BRONZE_DOOR_4133_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{4133}, 0, 0, -1, Turn.NONE,
		new short[]{24, 12, 61}, new short[]{5652, 5652, 5652},
		ObjectID.SHADELAIR_BRONZEDOOR),

	/** 2005 def 4109 "Solid silver door", mesh 4133, intact in the live cache. */
	CLASSIC_SOLID_SILVER_DOOR_4133_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{4133}, 0, 0, -1, Turn.NONE,
		new short[]{24, 12, 61}, new short[]{-22450, -22450, -22450},
		ObjectID.SHADELAIR_SILVERDOOR),

	/** 2005 def 4107 "Solid steel door", mesh 4133, intact in the live cache. */
	CLASSIC_SOLID_STEEL_DOOR_4133_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{4133}, 0, 0, -1, Turn.NONE,
		new short[]{24, 12}, new short[]{61, 61},
		ObjectID.SHADELAIR_STEELDOOR),

	/** 2005 def 2411 "Sturdy door", mesh 576, intact in the live cache. */
	CLASSIC_STURDY_DOOR_576_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.ZANARISMARKETDOOR),

	/** 2005 def 2411 "Sturdy door", mesh 634, intact in the live cache. */
	CLASSIC_STURDY_DOOR_634_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.ZANARISMARKETDOOR),

	/** 2005 def 2337 "Sturdy door", mesh 638, intact in the live cache. */
	CLASSIC_STURDY_DOOR_638_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{638}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.BKFORTRESSDOOR1, ObjectID.BKFORTRESSDOOR3),

	/** 2005 def 2337 "Sturdy door", mesh 678, intact in the live cache. */
	CLASSIC_STURDY_DOOR_678_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{678}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.BKFORTRESSDOOR1, ObjectID.BKFORTRESSDOOR3),

	/** 2005 def 4672 "Throne Room Door", mesh 638, intact in the live cache. */
	CLASSIC_THRONE_ROOM_DOOR_638_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{638}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.MISC_ULBY_THRONEROOMDOOR),

	/** 2005 def 4672 "Throne Room Door", mesh 678, intact in the live cache. */
	CLASSIC_THRONE_ROOM_DOOR_678_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{678}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.MISC_ULBY_THRONEROOMDOOR),

	/** 2005 def 2055 "Unnamed", mesh 576, intact in the live cache. */
	CLASSIC_UNNAMED_576_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{0, 4762},
		ObjectID.ELENADOOR2OPEN),

	/** 2005 def 2070 "Unnamed", mesh 576, intact in the live cache. */
	CLASSIC_UNNAMED_576_DIAGONAL_WALL_2(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{576}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.WYDINDOOROPEN),

	/** 2005 def 2055 "Unnamed", mesh 634, intact in the live cache. */
	CLASSIC_UNNAMED_634_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{0, 4762},
		ObjectID.ELENADOOR2OPEN),

	/** 2005 def 2070 "Unnamed", mesh 634, intact in the live cache. */
	CLASSIC_UNNAMED_634_WALL_2(Source.LIVE_CACHE, Placement.WALL, new int[]{634}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.WYDINDOOROPEN),

	/** 2005 def 3744 "Unnamed", mesh 638, intact in the live cache. */
	CLASSIC_UNNAMED_638_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{638}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.CASTLEDOOR_INACTIVE, ObjectID.MISC_ULBY_THRONEROOMDOOR_INACTIVE),

	/** 2005 def 3744 "Unnamed", mesh 678, intact in the live cache. */
	CLASSIC_UNNAMED_678_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{678}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{45, 4762},
		ObjectID.CASTLEDOOR_INACTIVE, ObjectID.MISC_ULBY_THRONEROOMDOOR_INACTIVE),

	/** 2005 def 1565 "Unnamed", mesh 945. */
	CLASSIC_UNNAMED_945_WALL(Source.BUNDLE, Placement.WALL, new int[]{945}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.INACTIVEFENCEGATE_R),

	/** 2005 def 2052 "Unnamed", mesh 966, intact in the live cache. */
	CLASSIC_UNNAMED_966_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{966}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GUIDORGATELOPEN),

	/** 2005 def 994 "Unnamed", mesh 972. */
	CLASSIC_UNNAMED_972_WALL(Source.BUNDLE, Placement.WALL, new int[]{972}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WOODENRAILING),

	/** 2005 def 996 "Unnamed", mesh 972. */
	CLASSIC_UNNAMED_972_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{972}, 0, 0, -1, Turn.NONE,
		new short[]{5012}, new short[]{8103},
		ObjectID.GOLDENRAILING),

	/** 2005 def 1009 "Unnamed", mesh 972. */
	CLASSIC_UNNAMED_972_WALL_3(Source.BUNDLE, Placement.WALL, new int[]{972}, 0, 0, -1, Turn.NONE,
		new short[]{5012}, new short[]{-25532},
		ObjectID.WOODENRAILING_BLUE),

	/** 2005 def 994 "Unnamed", mesh 976. */
	CLASSIC_UNNAMED_976_DIAGONAL_WALL(Source.BUNDLE, Placement.DIAGONAL_WALL, new int[]{976}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WOODENRAILING),

	/** 2005 def 996 "Unnamed", mesh 976. */
	CLASSIC_UNNAMED_976_DIAGONAL_WALL_2(Source.BUNDLE, Placement.DIAGONAL_WALL, new int[]{976}, 0, 0, -1, Turn.NONE,
		new short[]{5012}, new short[]{8103},
		ObjectID.GOLDENRAILING),

	/** 2005 def 1009 "Unnamed", mesh 976. */
	CLASSIC_UNNAMED_976_DIAGONAL_WALL_3(Source.BUNDLE, Placement.DIAGONAL_WALL, new int[]{976}, 0, 0, -1, Turn.NONE,
		new short[]{5012}, new short[]{-25532},
		ObjectID.WOODENRAILING_BLUE),

	/** 2005 def 232 "Unnamed", mesh 1881, intact in the live cache. */
	CLASSIC_UNNAMED_1881_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{1881}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHIGHERWALL_BACKEDGEL),

	/** 2005 def 233 "Unnamed", mesh 1881. */
	CLASSIC_UNNAMED_1881_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{1881}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.SHIPHIGHERWALL_BACKEDGER),

	/** 2005 def 230 "Unnamed", mesh 1896, intact in the live cache. */
	CLASSIC_UNNAMED_1896_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{1896}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHIGHERWALL_LOW),

	/** 2005 def 231 "Unnamed", mesh 1907, intact in the live cache. */
	CLASSIC_UNNAMED_1907_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{1907}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHIGHERWALL_BACK),

	/** 2005 def 4110 "Unnamed", mesh 4133, intact in the live cache. */
	CLASSIC_UNNAMED_4133_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{4133}, 0, 0, -1, Turn.NONE,
		new short[]{24, 12, 61}, new short[]{5652, 5652, 5652},
		ObjectID.SHADELAIR_DOORINAC),

	/** 2005 def 5401 "Unnamed", mesh 5302. */
	CLASSIC_UNNAMED_5302_WALL(Source.BUNDLE, Placement.WALL, new int[]{5302}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.AHOY_GHOSTSHIPHIGHERWALL_BACKEDGEL),

	/** 2005 def 5402 "Unnamed", mesh 5302. */
	CLASSIC_UNNAMED_5302_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{5302}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{}, new short[]{},
		ObjectID.AHOY_GHOSTSHIPHIGHERWALL_BACKEDGER),

	/** 2005 def 5440 "Unnamed", mesh 5334, intact in the live cache. */
	CLASSIC_UNNAMED_5334_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{5334}, 0, 0, -1, Turn.NONE,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALLS),

	/** 2005 def 5440 "Unnamed", mesh 5338, intact in the live cache. */
	CLASSIC_UNNAMED_5338_DIAGONAL_WALL(Source.LIVE_CACHE, Placement.DIAGONAL_WALL, new int[]{5338}, 0, 0, -1, Turn.NONE,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALLS),

	/** 2005 def 5442 "Unnamed", mesh 5339, intact in the live cache. */
	CLASSIC_UNNAMED_5339_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{5339}, 0, 0, -1, Turn.NONE,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALL_CRUMBLY_2),

	/** 2005 def 5444 "Unnamed", mesh 5339. */
	CLASSIC_UNNAMED_5339_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{5339}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALL_CRUMBLY_2_MIRROR),

	/** 2005 def 5441 "Unnamed", mesh 5340, intact in the live cache. */
	CLASSIC_UNNAMED_5340_WALL(Source.LIVE_CACHE, Placement.WALL, new int[]{5340}, 0, 0, -1, Turn.NONE,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALL_CRUMBLY_1),

	/** 2005 def 5443 "Unnamed", mesh 5340. */
	CLASSIC_UNNAMED_5340_WALL_2(Source.BUNDLE, Placement.WALL, new int[]{5340}, 0, 0, -1, Turn.NONE, Mirror.MIRRORED,
		new short[]{13501, 13493, 13485}, new short[]{12467, 13596, 13596},
		ObjectID.AHOY_HARBOURWALL_CRUMBLY_1_MIRROR),

	/** 2005 def 904 "Dragon's head", mesh 2076, intact in the live cache. */
	CLASSIC_DRAGON_S_HEAD_2076_WALL_DECORATION(Source.LIVE_CACHE, Placement.WALL_DECORATION, new int[]{2076}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAGONMOUNTEDHEAD),

	/** 2005 def 905 "Dragon's head", mesh 2076, intact in the live cache. */
	CLASSIC_DRAGON_S_HEAD_2076_WALL_DECORATION_2(Source.LIVE_CACHE, Placement.WALL_DECORATION, new int[]{2076}, 0, 0, -1, Turn.NONE,
		new short[]{61}, new short[]{926},
		ObjectID.DRAGONMOUNTEDHEAD_RED, ObjectID.DRAGONMOUNTEDHEAD_RED_HEIGHT_OFFSET),

	/** 2005 def 3570 "Plank", mesh 3637. */
	CLASSIC_PLANK_3637_GROUND_DECORATION(Source.BUNDLE, Placement.GROUND_DECORATION, new int[]{3637}, 0, 0, -1, Turn.NONE,
		new short[]{61}, new short[]{6449},
		ObjectID.AGILITYARENA_PLANK, ObjectID.AGILITYARENA_PLANK_MIDDLE,
		ObjectID.ROOFTOPS_ARDY_PLANK),

	/** 2005 def 4370 "Shelf", mesh 4317, intact in the live cache. */
	CLASSIC_SHELF_4317_WALL_DECORATION(Source.LIVE_CACHE, Placement.WALL_DECORATION, new int[]{4317}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.VIKING_SHELF_BUCKET),

	/** 2005 def 2652 "Sinclair mansion drain", mesh 2027, intact in the live cache. */
	CLASSIC_SINCLAIR_MANSION_DRAIN_2027_WALL_DECORATION(Source.LIVE_CACHE, Placement.WALL_DECORATION, new int[]{2027}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MURDERDRAIN),

	/** 2005 def 706 "Unnamed", mesh 2109. */
	CLASSIC_UNNAMED_2109_WALL_DECORATION(Source.BUNDLE, Placement.WALL_DECORATION, new int[]{2109}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.FLOORWEB);
	// END GENERATED SCENERY

	// BEGIN GENERATED SCENERY SETS
	/** The generated furniture scenery. */
	static final Set<RetroScenery> CLASSIC_FURNITURE = Collections.unmodifiableSet(EnumSet.range(CLASSIC_BARREL_1460, CLASSIC_UNNAMED_4898_2));

	/** The generated access scenery. */
	static final Set<RetroScenery> CLASSIC_ACCESS = Collections.unmodifiableSet(EnumSet.range(CLASSIC_CART_TUNNEL_4887, CLASSIC_STAIRS_4878_2));

	/** The generated nature scenery. */
	static final Set<RetroScenery> CLASSIC_NATURE = Collections.unmodifiableSet(EnumSet.range(CLASSIC_BANANA_TREE_1630, CLASSIC_TREE_STUMP_1695_4));

	/** The generated walls scenery. */
	static final Set<RetroScenery> CLASSIC_WALLS = Collections.unmodifiableSet(EnumSet.range(CLASSIC_CITY_GATE_1509_WALL, CLASSIC_UNNAMED_5340_WALL_2));

	/** The generated decor scenery. */
	static final Set<RetroScenery> CLASSIC_DECOR = Collections.unmodifiableSet(EnumSet.range(CLASSIC_DRAGON_S_HEAD_2076_WALL_DECORATION, CLASSIC_UNNAMED_2109_WALL_DECORATION));

	// END GENERATED SCENERY SETS

	/** Where the 2005 mesh comes from. */
	enum Source
	{
		/** The bundle, under its 2005 model id - the live cache no longer has it. */
		BUNDLE,
		/** The live cache, at its 2005 model id, which still holds it unchanged. */
		LIVE_CACHE,
		/** Nowhere: the live object is hidden and nothing stands in for it. */
		NONE
	}

	/** Quarter turns from the live object's orientation to the 2005 one's. */
	enum Turn
	{
		NONE, QUARTER, HALF, THREE_QUARTERS;

		int quarters()
		{
			return ordinal();
		}
	}

	/**
	 * Whether the live objects are drawn mirrored (a definition's opcode 62): the other leaf of a
	 * double door or gate. The client mirrors such a model before it turns it, and so does the
	 * stand-in.
	 */
	enum Mirror
	{
		MIRRORED
	}

	/** How a scenery object sits in the scene, which decides how its stand-in is placed. */
	enum Placement
	{
		/** On a wall, placement types 4-8. */
		WALL_DECORATION,
		/** Standing on its tiles, placement types 10 and 11. */
		GAME_OBJECT,
		/**
		 * A straight wall on a tile's edge, placement type 0 - a door, a gate, a stretch of fence.
		 * Its corner pieces, types 1 to 3, are models of their own and stay as they are.
		 */
		WALL,
		/** A wall across a tile's diagonal, placement type 9, which the client places as a game object. */
		DIAGONAL_WALL,
		/** Flat on the ground, placement type 22. */
		GROUND_DECORATION
	}

	/**
	 * Each object id's scenery, by placement: a door's straight model and its diagonal one are
	 * different meshes, so one id can be claimed once per placement and no more.
	 */
	private static final Map<Integer, Map<Placement, RetroScenery>> BY_OBJECT_ID = new HashMap<>();

	static
	{
		for (RetroScenery scenery : values())
		{
			for (int objectId : scenery.objectIds)
			{
				RetroScenery previous = BY_OBJECT_ID.computeIfAbsent(objectId, id -> new EnumMap<>(Placement.class))
					.put(scenery.placement, scenery);
				if (previous != null)
				{
					throw new IllegalStateException("Object " + objectId + " is claimed by both "
						+ previous + " and " + scenery);
				}
			}
		}
	}

	final Source source;
	final Placement placement;

	/**
	 * The 2005 model id, which the bundle or the live cache - as {@link #source} says - holds the mesh
	 * under. For a scenery of several parts, the first, which the stand-in's carrier is loaded at.
	 */
	final int meshId;

	final Turn turn;

	/** Whether the stand-in is drawn mirrored, as the live objects are - see {@link Mirror}. */
	final boolean mirrored;

	/** Every part of the 2005 model, merged into one in this order. */
	private final int[] meshIds;

	/** The 2005 definition's lighting adjustments, on top of the client's base. */
	final int ambient;
	final int contrast;

	/** The sequence the 2005 definition loops (opcode 24), or -1 for a scenery that stands still. */
	final int animationId;

	/** The 2005 definition's recolour pairs (opcode 40), as parallel arrays, applied before lighting. */
	private final short[] recolorFind;
	private final short[] recolorReplace;

	private final int[] objectIds;

	RetroScenery(Placement placement, int meshId, int ambient, int contrast, int... objectIds)
	{
		this(Source.BUNDLE, placement, meshId, ambient, contrast, objectIds);
	}

	RetroScenery(Source source, Placement placement, int meshId, int ambient, int contrast, int... objectIds)
	{
		this(source, placement, meshId, ambient, contrast, Turn.NONE, objectIds);
	}

	RetroScenery(Source source, Placement placement, int meshId, int ambient, int contrast, Turn turn, int... objectIds)
	{
		this(source, placement, new int[]{meshId}, ambient, contrast, -1, turn, new short[0], new short[0], objectIds);
	}

	RetroScenery(Source source, Placement placement, int[] meshIds, int ambient, int contrast, int animationId,
		short[] recolorFind, short[] recolorReplace, int... objectIds)
	{
		this(source, placement, meshIds, ambient, contrast, animationId, Turn.NONE, recolorFind, recolorReplace, objectIds);
	}

	RetroScenery(Source source, Placement placement, int[] meshIds, int ambient, int contrast, int animationId,
		Turn turn, short[] recolorFind, short[] recolorReplace, int... objectIds)
	{
		this(source, placement, meshIds, ambient, contrast, animationId, turn, false, recolorFind, recolorReplace, objectIds);
	}

	RetroScenery(Source source, Placement placement, int[] meshIds, int ambient, int contrast, int animationId,
		Turn turn, Mirror mirror, short[] recolorFind, short[] recolorReplace, int... objectIds)
	{
		this(source, placement, meshIds, ambient, contrast, animationId, turn, mirror != null, recolorFind, recolorReplace, objectIds);
	}

	private RetroScenery(Source source, Placement placement, int[] meshIds, int ambient, int contrast, int animationId,
		Turn turn, boolean mirrored, short[] recolorFind, short[] recolorReplace, int[] objectIds)
	{
		if ((source == Source.NONE) != (meshIds[0] == -1))
		{
			throw new IllegalArgumentException("Only a hidden scenery has no mesh");
		}
		if (source == Source.NONE && placement != Placement.GAME_OBJECT)
		{
			throw new IllegalArgumentException("Only a game object is hidden without a stand-in");
		}
		if (source == Source.LIVE_CACHE && meshIds.length != 1)
		{
			throw new IllegalArgumentException("A live cache scenery is drawn from one model");
		}
		if (animationId != -1 && placement != Placement.GAME_OBJECT)
		{
			throw new IllegalArgumentException("Only a game object's stand-in animates");
		}
		if (mirrored && (source != Source.BUNDLE || animationId != -1))
		{
			// A live cache carrier is the 2005 model itself, drawn as it is; only a bundled mesh is mirrored
			throw new IllegalArgumentException("Only a still, bundled scenery is mirrored");
		}
				if (recolorFind.length != recolorReplace.length)
		{
			throw new IllegalArgumentException(recolorFind.length + " colours to find for " + recolorReplace.length + " replacements");
		}

		this.source = source;
		this.placement = placement;
		this.meshId = meshIds[0];
		this.meshIds = meshIds;
		this.turn = turn;
		this.mirrored = mirrored;
		this.ambient = ambient;
		this.contrast = contrast;
		this.animationId = animationId;
		this.recolorFind = recolorFind;
		this.recolorReplace = recolorReplace;
		this.objectIds = objectIds;
	}

	/** Whether the live object is hidden with nothing drawn in its place. */
	boolean isHideOnly()
	{
		return source == Source.NONE;
	}

	/** Whether the stand-in plays {@link #animationId}, posed on every draw. */
	boolean isAnimated()
	{
		return animationId != -1;
	}

	int[] getMeshIds()
	{
		return meshIds.clone();
	}

	short[] getRecolorFind()
	{
		return recolorFind.clone();
	}

	short[] getRecolorReplace()
	{
		return recolorReplace.clone();
	}

	/**
	 * Whether the 2005 mesh paints detail onto a surface by priority, where a depth-buffered
	 * renderer would hide it, and so has its decals lifted to the front. The wardrobes' doors lie
	 * partly behind the cabinet front. Decided per mesh, from measuring each, rather than for all:
	 * the lift leaves the other meshes' vertices where they are, but would still bias their
	 * higher-priority faces toward the camera.
	 */
	boolean hasPaintedDetail()
	{
		return this == WARDROBE || this == WARDROBE_OPEN || this == WARDROBE_OPEN_SKELETON;
	}

	int[] getObjectIds()
	{
		return objectIds.clone();
	}

	/** The scenery a live object id stands for, or null. */
	static RetroScenery forObject(int objectId)
	{
		Map<Placement, RetroScenery> placements = BY_OBJECT_ID.get(objectId);
		return placements == null ? null : placements.values().iterator().next();
	}

	/** The scenery an object id is restored as when placed the given way, or null. */
	static RetroScenery forObject(int objectId, Placement placement)
	{
		Map<Placement, RetroScenery> placements = BY_OBJECT_ID.get(objectId);
		return placements == null ? null : placements.get(placement);
	}

	/**
	 * The scenery a scene object is placed as, or null - for an object of no restored id, or one
	 * placed in a way its stand-in cannot reproduce.
	 *
	 * <p>The placement checks are load-bearing: this is also asked about temporary entities, the
	 * stand-ins among them, and those must never match. A stand-in's own object has no
	 * centrepiece placement bits, so it never passes the game object check.
	 */
	static RetroScenery forObject(TileObject object)
	{
		if (BY_OBJECT_ID.get(object.getId()) == null)
		{
			return null;
		}

		if (object instanceof DecorativeObject)
		{
			return RetroDecorController.isSupportedType(ObjectPlacement.type(((DecorativeObject) object).getConfig()))
				? forObject(object.getId(), Placement.WALL_DECORATION) : null;
		}
		if (object instanceof WallObject)
		{
			return ObjectPlacement.type(((WallObject) object).getConfig()) == ObjectPlacement.TYPE_WALL
				? forObject(object.getId(), Placement.WALL) : null;
		}
		if (object instanceof GroundObject)
		{
			return ObjectPlacement.type(((GroundObject) object).getConfig()) == ObjectPlacement.TYPE_GROUND_DECORATION
				? forObject(object.getId(), Placement.GROUND_DECORATION) : null;
		}
		if (object instanceof GameObject)
		{
			int type = ObjectPlacement.type(((GameObject) object).getConfig());
			if (type == ObjectPlacement.TYPE_CENTREPIECE || type == ObjectPlacement.TYPE_DIAGONAL_CENTREPIECE)
			{
				return forObject(object.getId(), Placement.GAME_OBJECT);
			}
			return type == ObjectPlacement.TYPE_DIAGONAL_WALL ? forObject(object.getId(), Placement.DIAGONAL_WALL) : null;
		}
		return null;
	}
}
