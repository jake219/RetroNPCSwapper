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
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameObject;
import net.runelite.api.TileObject;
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
	/** 2005 def 2672 "An experimental anvil", mesh 1251. */
	CLASSIC_AN_EXPERIMENTAL_ANVIL_1251(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1251}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.EXPERIMENTAL_ANVIL),

	/** 2005 def 4306 "Anvil", mesh 1251. */
	CLASSIC_ANVIL_1251(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1251}, 0, 0, -1, Turn.NONE,
		new short[]{28}, new short[]{5272},
		ObjectID.VIKING_ANVIL),

	/** 2005 def 837 "Axe cabinet", mesh 1160. */
	CLASSIC_AXE_CABINET_1160(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1160}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABINET_AXES),

	/** 2005 def 838 "Axe cabinet", mesh 1160. */
	CLASSIC_AXE_CABINET_1160_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1160}, 0, 0, -1, Turn.NONE,
		new short[]{8860}, new short[]{6080},
		ObjectID.ORANGECABINET_AXES),

	/** 2005 def 4483 "Bank chest", mesh 1226. */
	CLASSIC_BANK_CHEST_1226(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.THBANKCHEST, ObjectID.CASTLEWARS_BANKCHEST, ObjectID.BLAST_BANK_CHEST),

	/** 2005 def 591 "Bank table", mesh 1229. */
	CLASSIC_BANK_TABLE_1229(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1229}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BANKTABLE2),

	/** 2005 def 590 "Bank table", mesh 1262. */
	CLASSIC_BANK_TABLE_1262(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1262}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BANKTABLE),

	/** 2005 def 2619 "Barrel", mesh 1460, intact in the live cache. */
	CLASSIC_BARREL_1460(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1460}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GERTRUDEEMPTY_BARREL, ObjectID.THMINEBARREL_EMPTY),

	/** 2005 def 875 "Bath", mesh 1284. */
	CLASSIC_BATH_1284(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1284}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BATH, 47956),

	/** 2005 def 871 "Bath pipes", mesh 1264. */
	CLASSIC_BATH_PIPES_1264(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1264}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BATHPIPES),

	/** 2005 def 423 "Bed", mesh 1239. */
	CLASSIC_BED_1239(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1239}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.POORBED2, ObjectID.SHAMAN_POOR_BED),

	/** 2005 def 4288 "Bed", mesh 1239. */
	CLASSIC_BED_1239_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1239}, 0, 0, -1, Turn.NONE,
		new short[]{8286, 115, 4882}, new short[]{6484, 6364, 7446},
		ObjectID.VIKING_POORBED),

	/** 2005 def 422 "Bed", mesh 1277. */
	CLASSIC_BED_1277(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1277}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.POORBED, 48777, 48778),

	/** 2005 def 424 "Bed", mesh 1288. */
	CLASSIC_BED_1288(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1288}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BIGBED, ObjectID.FEUD_MAYORS_BED, ObjectID.VC_BIGBED),

	/** 2005 def 425 "Bed", mesh 1288. */
	CLASSIC_BED_1288_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1288}, 0, 0, -1, Turn.NONE,
		new short[]{924, 8770}, new short[]{6080, 21283},
		ObjectID.BIGBED_ORANGE),

	/** 2005 def 432 "Bed", mesh 1955. */
	CLASSIC_BED_1955(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1955}, 0, 0, -1, Turn.QUARTER,
		new short[]{}, new short[]{},
		ObjectID.SPOOKYBED),

	/** 2005 def 1106 "Bench", mesh 1496. */
	CLASSIC_BENCH_1496(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1496}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BENCH),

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

	/** 2005 def 381 "Bookcase", mesh 1245. */
	CLASSIC_BOOKCASE_1245(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1245}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BOOKCASE2),

	/** 2005 def 380 "Bookcase", mesh 1263. */
	CLASSIC_BOOKCASE_1263(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1263}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BOOKCASE, ObjectID.BOOKCASE_WATERFALL_QUEST, ObjectID.DIGBOOKCASE,
		ObjectID.CAPT_SIAD_BOOKCASE, ObjectID.HORROR_BOOKCASE, ObjectID.TWOCATS_BOOKCASE, 61302,
		61303, 61304, 61305, 61306),

	/** 2005 def 157 "Bookcase", mesh 1764, intact in the live cache. */
	CLASSIC_BOOKCASE_1764(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1764}, 0, 0, -1, Turn.NONE,
		new short[]{2, 24}, new short[]{23, 9098},
		ObjectID.HAUNTEDBOOKCASEOPEN),

	/** 2005 def 836 "Bow cabinet", mesh 1243. */
	CLASSIC_BOW_CABINET_1243(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1243}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABINET_BOWS),

	/** 2005 def 839 "Bow cabinet", mesh 1243. */
	CLASSIC_BOW_CABINET_1243_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1243}, 0, 0, -1, Turn.NONE,
		new short[]{5772, 8860}, new short[]{70, -22431},
		ObjectID.CABINET_BOWS_WHITE, ObjectID.CABINET_BOWS_OFFSET_FOR_FALADOR_CASTLE_WALL),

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

	/** 2005 def 347 "Cabinet", mesh 1187. */
	CLASSIC_CABINET_1187(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1187}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABINET2),

	/** 2005 def 397 "Cabinet", mesh 1187. */
	CLASSIC_CABINET_1187_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1187}, 0, 0, -1, Turn.NONE,
		new short[]{7952, 5772, 8860, 70}, new short[]{-22266, -22266, -22266, -22266},
		ObjectID.CABINET2_DARK),

	/** 2005 def 346 "Cabinet", mesh 1274. */
	CLASSIC_CABINET_1274(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1274}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABINET, 58925),

	/** 2005 def 2379 "Campsite bed", mesh 1277. */
	CLASSIC_CAMPSITE_BED_1277(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1277}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CAMPSITE_BED),

	/** 2005 def 307 "Cart", mesh 1480. */
	CLASSIC_CART_1480(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1480}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CART, 41457),

	/** 2005 def 5352 "Cart", mesh 1480. */
	CLASSIC_CART_1480_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1480}, 0, 0, -1, Turn.NONE,
		new short[]{7582, 7830, 33}, new short[]{10776, 11024, 21526},
		ObjectID.AHOY_CART),

	/** 2005 def 76 "Chest", mesh 1226. */
	CLASSIC_CHEST_1226(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ARENA_GUARD_CHEST_OPEN, ObjectID.OPENDUNGEONCHEST, ObjectID.DIGCHESTOPEN,
		ObjectID.BROKENSAMPLECHESTCLOSED, ObjectID.ORACLECHESTOPEN, ObjectID.FUNCHESTOPEN,
		ObjectID.OPENCANDLECHEST, ObjectID.TOTEMOPENCHEST, ObjectID.CAVEWITCHCHESTOPEN,
		ObjectID.FENK_CHEST_OPEN, ObjectID.MACRO_MAZE_CHESTEMPTY, ObjectID.MM2_AGILITY_CHEST_OPEN,
		ObjectID.MM2_THIEVING_CHEST_OPEN, ObjectID.PISCQUEST_CHEST_OPEN, 35849),

	/** 2005 def 2404 "Chest", mesh 1226. */
	CLASSIC_CHEST_1226_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.PHOENIXOPENCHEST),

	/** 2005 def 4168 "Chest", mesh 1226. */
	CLASSIC_CHEST_1226_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41, 11171}, new short[]{3350, 7326},
		ObjectID.VIKING_SEER_CHEST_OPEN, ObjectID.VIKING_CHEST_OPEN),

	/** 2005 def 75 "Chest", mesh 1249. */
	CLASSIC_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ARENA_GUARD_CHEST_SHUT, ObjectID.PIRATECHEST, ObjectID.SHUTDUNGEONCHEST,
		ObjectID.DIGCHESTCLOSED, ObjectID.ORACLECHESTSHUT, ObjectID.FUNCHESTSHUT,
		ObjectID.SHUTCANDLECHEST, ObjectID.CAPTAIN_SIADS_CHEST_CLOSED, ObjectID.TOTEMSHUTCHEST,
		ObjectID.TOBANCHEST, ObjectID.SHUTTANOTHCHEST1, ObjectID.SHUTTANOTHCHEST2,
		ObjectID.CAVEWITCHCHEST, ObjectID.UPASSSHUTCHEST1, ObjectID.FENK_CHEST_CLOSED,
		ObjectID.LOST_TRIBE_CHEST, ObjectID.TRAPCHEST1, ObjectID.TRAPCHEST2, ObjectID.TRAPCHEST3,
		ObjectID.TRAPCHEST4, ObjectID.TRAPCHEST5, ObjectID.EMPTYTRAPCHEST, ObjectID.EMPTYPICKCHEST,
		ObjectID.PICKCHEST3, ObjectID.MACRO_MAZE_CHEST, ObjectID.WILDERNESS_ROGUE_CHEST,
		ObjectID.MM2_AGILITY_CHEST_CLOSED, ObjectID.MM2_THIEVING_CHEST_CLOSED, 34941, 35848, 41760,
		41761, 41762),

	/** 2005 def 2403 "Chest", mesh 1249. */
	CLASSIC_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.PHOENIXSHUTCHEST),

	/** 2005 def 4167 "Chest", mesh 1249. */
	CLASSIC_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41, 11171}, new short[]{3350, 7326},
		ObjectID.VIKING_SEER_CHEST_CLOSED, ObjectID.VIKING_CHEST_CLOSED),

	/** 2005 def 103 "Closed chest", mesh 1249. */
	CLASSIC_CLOSED_CHEST_1249(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.IKOV_CHESTCLOSED, ObjectID.CHESTCLOSED, ObjectID.SHUTTWISTEDCHEST,
		ObjectID.CHESTCLOSED_KHAZARD, ObjectID.GRANDTREE_CHESTCLOSED, ObjectID.CHESTLOCKED,
		ObjectID.ICS_CHESTCLOSED, ObjectID.MOURNING_OFFICE_CHEST_CLOSED,
		ObjectID.MOURNING_INACTIVE_CHEST_CLOSED, ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_2_CLOSED,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_3_CLOSED,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_4_CLOSED,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_5_CLOSED,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_6_CLOSED, ObjectID.KR_CAM_CHESTCLOSED,
		ObjectID.DS2_OGRE_CORSAIR_CHEST_LOCKED, ObjectID.TWOCATS_CHEST, 35835, 35961),

	/** 2005 def 170 "Closed chest", mesh 1249. */
	CLASSIC_CLOSED_CHEST_1249_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{3625},
		ObjectID.MUDDY_CHESTCLOSED),

	/** 2005 def 172 "Closed chest", mesh 1249. */
	CLASSIC_CLOSED_CHEST_1249_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{-22467},
		ObjectID.CRYSTAL_CHESTCLOSED),

	/** 2005 def 376 "Closed chest", mesh 1249. */
	CLASSIC_CLOSED_CHEST_1249_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1249}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.CHESTCLOSEDGOLD, ObjectID.CHESTLOCKEDGOLD),

	/** 2005 def 2615 "Coffin", mesh 1362, intact in the live cache. */
	CLASSIC_COFFIN_1362(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1362}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.VAMPCOFFINOPEN),

	/** 2005 def 2145 "Coffin", mesh 1365, intact in the live cache. */
	CLASSIC_COFFIN_1365(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1365}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHUTGHOSTCOFFIN),

	/** 2005 def 4172 "Cooking range", mesh 1219. */
	CLASSIC_COOKING_RANGE_1219(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1219}, 0, 0, -1, Turn.NONE,
		new short[]{2, 12}, new short[]{22, 5388},
		ObjectID.VIKING_SEER_RANGE),

	/** 2005 def 1013 "Cooking shelves", mesh 1271. */
	CLASSIC_COOKING_SHELVES_1271(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1271}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.COOKINGSHELVES, 40024, 46589, 46852),

	/** 2005 def 661 "Corpse", mesh 1079. */
	CLASSIC_CORPSE_1079(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1079}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CORPSE2, ObjectID.CORPSE2_NOBLOCK),

	/** 2005 def 665 "Corpse", mesh 1079. */
	CLASSIC_CORPSE_1079_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1079}, 0, 0, -1, Turn.NONE,
		new short[]{6241}, new short[]{28},
		ObjectID.CORPSE2_BURNT),

	/** 2005 def 3798 "Corpse", mesh 1079. */
	CLASSIC_CORPSE_1079_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1079}, 0, 0, -1, Turn.NONE,
		new short[]{6241}, new short[]{7500},
		ObjectID.TROLL_CORPSE2, ObjectID.ROGUESDEN_CORPSE2),

	/** 2005 def 3972 "Corpse", mesh 1079. */
	CLASSIC_CORPSE_1079_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1079}, 0, 0, -1, Turn.NONE,
		new short[]{6241}, new short[]{21646},
		ObjectID.REGICIDE_CORPSE2),

	/** 2005 def 2791 "Counter", mesh 723, intact in the live cache. */
	CLASSIC_COUNTER_723(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{723}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ROCKCOUNTER, ObjectID.EMPTY_ROCK_CAKE_COUNTER),

	/** 2005 def 612 "Counter", mesh 1148. */
	CLASSIC_COUNTER_1148(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1148}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.COUNTER),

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

	/** 2005 def 348 "Drawers", mesh 1154. */
	CLASSIC_DRAWERS_1154(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1154}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS1, 34939),

	/** 2005 def 350 "Drawers", mesh 1155. */
	CLASSIC_DRAWERS_1155(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1155}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS2, ObjectID.SITHIKS_DRAWERS, 46848),

	/** 2005 def 352 "Drawers", mesh 1156. */
	CLASSIC_DRAWERS_1156(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1156}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS3),

	/** 2005 def 353 "Drawers", mesh 1167. */
	CLASSIC_DRAWERS_1167(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1167}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS3OPEN),

	/** 2005 def 351 "Drawers", mesh 1236. */
	CLASSIC_DRAWERS_1236(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1236}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRAWERS2OPEN),

	/** 2005 def 373 "Dresser", mesh 1206. */
	CLASSIC_DRESSER_1206(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1206}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DRESSER),

	/** 2005 def 254 "Figurehead", mesh 1880, intact in the live cache. */
	CLASSIC_FIGUREHEAD_1880(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1880}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.STERN_BUST),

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

	/** 2005 def 153 "Fountain", mesh 1497. */
	CLASSIC_FOUNTAIN_1497(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1497}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.HAUNTEDFOUNTAIN, ObjectID.FOUNTAIN, ObjectID.WITCHFOUNTAIN,
		ObjectID.DRAYNOR_FOUNTAIN),

	/** 2005 def 880 "Fountain", mesh 1497. */
	CLASSIC_FOUNTAIN_1497_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1497}, 0, 0, -1, Turn.NONE,
		new short[]{28, 61}, new short[]{8103, 9129},
		ObjectID.GOLDFOUNTAIN),

	/** 2005 def 649 "Gallows", mesh 1498. */
	CLASSIC_GALLOWS_1498(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1498}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GALLOWS),

	/** 2005 def 683 "Grandfather clock", mesh 1947, intact in the live cache. */
	CLASSIC_GRANDFATHER_CLOCK_1947(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1947}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GRANDFATHERCLOCK),

	/** 2005 def 3183 "Hospital shelves", mesh 2133. */
	CLASSIC_HOSPITAL_SHELVES_2133(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2133}, 15, 15, -1, Turn.NONE,
		new short[]{8076}, new short[]{99},
		ObjectID.ARENA_HOSPITAL_SHELVES1),

	/** 2005 def 3184 "Hospital shelves", mesh 2134. */
	CLASSIC_HOSPITAL_SHELVES_2134(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2134}, 15, 15, -1, Turn.NONE,
		new short[]{8076}, new short[]{99},
		ObjectID.ARENA_HOSPITAL_SHELVES2),

	/** 2005 def 3185 "Hospital shelves", mesh 2135. */
	CLASSIC_HOSPITAL_SHELVES_2135(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2135}, 15, 15, -1, Turn.NONE,
		new short[]{8076}, new short[]{99},
		ObjectID.ARENA_HOSPITAL_SHELVES3),

	/** 2005 def 634 "Market stall", mesh 1421. */
	CLASSIC_MARKET_STALL_1421(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1421}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MARKET, ObjectID.RAG_MARKET_STALL_EMPTY, 51932),

	/** 2005 def 4276 "Market stall", mesh 1421. */
	CLASSIC_MARKET_STALL_1421_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1421}, 0, 0, -1, Turn.NONE,
		new short[]{127, -25532, 20, 5002}, new short[]{7357, 7473, 5392, 5392},
		ObjectID.VIKING_MARKET),

	/** 2005 def 5431 "Market stall", mesh 1421. */
	CLASSIC_MARKET_STALL_1421_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1421}, 0, 0, -1, Turn.NONE,
		new short[]{6932, 6684, 6371, 78, -25532}, new short[]{12698, 12818, 19660, 17575, 17575},
		ObjectID.AHOY_OLD_MARKET_2),

	/** 2005 def 1778 "Millstones", mesh 1378, intact in the live cache. */
	CLASSIC_MILLSTONES_1378(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1378}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MILL),

	/** 2005 def 104 "Open chest", mesh 1226. */
	CLASSIC_OPEN_CHEST_1226(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.IKOV_CHESTOPEN, ObjectID.CHESTOPEN, ObjectID.CHESTOPEN_KHAZARD,
		ObjectID.DUEL_CHESTOPEN, ObjectID.ICS_CHESTOPEN, ObjectID.MOURNING_OFFICE_CHEST_OPEN,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_2_OPEN, ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_3_OPEN,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_4_OPEN, ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_5_OPEN,
		ObjectID.MOURNING_TEMPLE_LIGHT_PARTS_6_OPEN, ObjectID.TWOCATS_CHEST_OPEN, 35836, 35962),

	/** 2005 def 171 "Open chest", mesh 1226. */
	CLASSIC_OPEN_CHEST_1226_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{3625},
		ObjectID.MUDDY_CHESTOPEN),

	/** 2005 def 173 "Open chest", mesh 1226. */
	CLASSIC_OPEN_CHEST_1226_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{-22467},
		ObjectID.CRYSTAL_CHESTOPEN),

	/** 2005 def 379 "Open chest", mesh 1226. */
	CLASSIC_OPEN_CHEST_1226_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1226}, 0, 0, -1, Turn.NONE,
		new short[]{41}, new short[]{11173},
		ObjectID.CHESTOPENGOLD),

	/** 2005 def 4949 "Points settings", mesh 4885. */
	CLASSIC_POINTS_SETTINGS_4885(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4885}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.HAUNTEDMINE_POINTS_INFO),

	/** 2005 def 2859 "Range", mesh 1219. */
	CLASSIC_RANGE_1219(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1219}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CARNILLEANRANGE, ObjectID.NEWBIERANGE, ObjectID.RANGE, 36699, 37728),

	/** 2005 def 1609 "Scaffold", mesh 2211. */
	CLASSIC_SCAFFOLD_2211(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2211}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TIMBER_SCAFOLD),

	/** 2005 def 1014 "Shelves", mesh 1150. */
	CLASSIC_SHELVES_1150(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1150}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.COOKINGSHELVESEMPTY),

	/** 2005 def 1011 "Shelves", mesh 1177. */
	CLASSIC_SHELVES_1177(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1177}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BARSHELF_FULL1),

	/** 2005 def 1012 "Shelves", mesh 1178. */
	CLASSIC_SHELVES_1178(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1178}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BARSHELF_FULL2),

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

	/** 2005 def 5359 "Skeleton", mesh 1079. */
	CLASSIC_SKELETON_1079(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1079}, 0, 0, -1, Turn.NONE,
		new short[]{6241}, new short[]{17587},
		ObjectID.AHOY_SKELETON_2),

	/** 2005 def 2375 "Specimen tray", mesh 1504, intact in the live cache. */
	CLASSIC_SPECIMEN_TRAY_1504(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1504}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SPECIMEN_TRAY),

	/** 2005 def 2006 "Statue of Glarial", mesh 1523, intact in the live cache. */
	CLASSIC_STATUE_OF_GLARIAL_1523(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1523}, 0, 0, -1, Turn.NONE,
		new short[]{61, 10363}, new short[]{-22483, 6587},
		ObjectID.STATUE_QUEEN_WATERFALL_QUEST),

	/** 2005 def 588 "Statue steps", mesh 1452. */
	CLASSIC_STATUE_STEPS_1452(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1452}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.STATUE_BASE),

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

	/** 2005 def 608 "Study desk", mesh 1291. */
	CLASSIC_STUDY_DESK_1291(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1291}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.STUDYDESK, ObjectID.FEUD_MAYORS_DESK),

	/** 2005 def 817 "Suit of armour", mesh 1214. */
	CLASSIC_SUIT_OF_ARMOUR_1214(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1214}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SUITOFARMOUR),

	/** 2005 def 818 "Suit of armour", mesh 1214. */
	CLASSIC_SUIT_OF_ARMOUR_1214_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1214}, 0, 0, -1, Turn.NONE,
		new short[]{61, 10153}, new short[]{18, 801},
		ObjectID.SUITOFARMOUR_DARKKNIGHT),

	/** 2005 def 819 "Suit of armour", mesh 1214. */
	CLASSIC_SUIT_OF_ARMOUR_1214_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1214}, 0, 0, -1, Turn.NONE,
		new short[]{61, 41, 926, 10153}, new short[]{-22431, 70, -25053, -25053},
		ObjectID.SUITOFARMOUR_WHITEKNIGHT),

	/** 2005 def 820 "Suit of armour", mesh 1214. */
	CLASSIC_SUIT_OF_ARMOUR_1214_4(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1214}, 0, 0, -1, Turn.NONE,
		new short[]{926, 10153}, new short[]{6080, 20382},
		ObjectID.SUITOFARMOUR_VARROCK),

	/** 2005 def 3696 "Suit of armour", mesh 1214. */
	CLASSIC_SUIT_OF_ARMOUR_1214_5(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1214}, 0, 0, -1, Turn.NONE,
		new short[]{926, 61, 41, 10153, 70, 49}, new short[]{33, 0, 8, 666, 0, 0},
		ObjectID.DEATH_SUITOFARMOUR),

	/** 2005 def 834 "Sword cabinet", mesh 1232. */
	CLASSIC_SWORD_CABINET_1232(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1232}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CABINET_SWORDS),

	/** 2005 def 835 "Sword cabinet", mesh 1232. */
	CLASSIC_SWORD_CABINET_1232_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1232}, 0, 0, -1, Turn.NONE,
		new short[]{8860}, new short[]{6080},
		ObjectID.ORANGECABINET_SWORDS),

	/** 2005 def 598 "Table", mesh 1157. */
	CLASSIC_TABLE_1157(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1157}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ROUNDTABLE),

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

	/** 2005 def 1028 "Vat", mesh 1295. */
	CLASSIC_VAT_1295(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1295}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TANNINGVAT),

	/** 2005 def 3402 "Workbench", mesh 3462. */
	CLASSIC_WORKBENCH_3462(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{3462}, 0, 0, -1, Turn.NONE,
		new short[]{61}, new short[]{7566},
		ObjectID.ELEMENTAL_WORKSHOP_WORKBENCH),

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

	/** 2005 def 4872 "Exit Sign", mesh 4732, intact in the live cache. */
	CLASSIC_EXIT_SIGN_4732(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4732}, 0, 0, -1, Turn.NONE,
		new short[]{61}, new short[]{7566},
		ObjectID.BUNKER_EXITSIGN),

	/** 2005 def 2589 "Hole", mesh 1845, intact in the live cache. */
	CLASSIC_HOLE_1845(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1845}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.SHIPHOLE),

	/** 2005 def 4412 "Iron ladder", mesh 4566. */
	CLASSIC_IRON_LADDER_4566(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4566}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.HORROR_LADDER_BASE, ObjectID.HORROR_LADDER_BASE2, ObjectID.DAGANNOTH_LADDER_BASE),

	/** 2005 def 2408 "Ladder", mesh 1203. */
	CLASSIC_LADDER_1203(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1203}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ENTRANALADDERTOP, ObjectID.TOBANLADDERDOWN, ObjectID.AGILITYARENA_LADDERDOWN,
		ObjectID.BOARDGAMES_LADDERDOWN, ObjectID.ROGUESDEN_PASSAGE_DOWN, ObjectID.NEWBIELADDERTOP1,
		ObjectID.NEWBIELADDERTOP2, ObjectID.VC_LADDER_DOWN, ObjectID.LADDER_CELLAR_INSIDE_DOWN,
		ObjectID.MGUILD_LADDER, 37942, 37956),

	/** 2005 def 2871 "Ladder", mesh 1203. */
	CLASSIC_LADDER_1203_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1203}, 0, 0, -1, Turn.NONE,
		new short[]{5660, 5784, 5908, 6032, 5006, 3980}, new short[]{33, 28, 24, 20, 16, 12},
		ObjectID.MAGEARENA_LADDER_TO_CELLAR),

	/** 2005 def 11 "Ladder", mesh 1208. */
	CLASSIC_LADDER_1208(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1208}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MCANNONLADDER, ObjectID.JEWELLERSLADDER, ObjectID.IKOV_TRAPLADDER,
		ObjectID.PUZZLE_LADDER, ObjectID.GNOME_CAVELADDER, ObjectID.WIZARDS_TOWER_LADDER,
		ObjectID.PARAMAYALADDERUP, ObjectID.PHOENIXLADDER, ObjectID.ZANARISLADDEROUT,
		ObjectID.SLUGLADDER, ObjectID.MONASTERYLADDER, ObjectID.WATCHLADDERUP,
		ObjectID.TOWERLADDER, ObjectID.MAGEARENA_LADDER_FROM_CELLAR,
		ObjectID.AGILITYARENA_LADDERUP, ObjectID.GRANDTREE_LADDERBOTTOM,
		ObjectID.BOARDGAMES_RUNELINK_LADDERUP_EXPERIENCED,
		ObjectID.BOARDGAMES_DRAUGHTS_LADDERUP_EXPERIENCED, ObjectID.BOARDGAMES_LADDERUP,
		ObjectID.HAUNTEDMINE_LADDER, ObjectID.HAUNTEDMINE_LADDER_1W,
		ObjectID.HAUNTEDMINE_LADDER_1NE, ObjectID.THRTTAVERNBASEMENTLADDER,
		ObjectID.ROVING_GOLRIE_LADDER_FROM_CELLAR, ObjectID.ZANARISLADDEROUT2, 53347, 56233),

	/** 2005 def 10 "Ladder", mesh 1215. */
	CLASSIC_LADDER_1215(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1215}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MCANNONLADDER2, ObjectID.PARAMAYALADDERDOWN, ObjectID.VT_MAZELADDERTOPENTRANCE,
		ObjectID.BOARDGAMES_RUNELINK_LADDERDOWN_EXPERIENCED,
		ObjectID.BOARDGAMES_DRAUGHTS_LADDERDOWN_EXPERIENCED, ObjectID.CASTLEWARS_LADDERTOP,
		ObjectID.FAVOUR_SEER_LADDERTOP, ObjectID.VC_LADDERTOP,
		ObjectID.BOARDGAMES_RUNEVERSI_LADDERDOWN_EXPERIENCED,
		ObjectID.BOARDGAMES_RUNESQUARES_LADDERDOWN_EXPERIENCED, ObjectID.LADDERTOP,
		ObjectID.LADDERTOP_DIRECTIONAL, ObjectID.DRAGONSLAYER_MELZAR_EXIT_LADDERTOP, 53348, 56229),

	/** 2005 def 133 "Ladder", mesh 1231, intact in the live cache. */
	CLASSIC_LADDER_1231(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1231}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PUZZLE_LADDER_TOP, ObjectID.WATCHLADDERDOWN, ObjectID.HAUNTEDMINE_LADDERTOP,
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

	/** 2005 def 3241 "Lever", mesh 1774. */
	CLASSIC_LEVER_1774(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1774}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.UPASS_LEVER_UP, ObjectID.PORTCULLIS_LEVER_UP,
		ObjectID.ELEMENTAL_WORKSHOP_WATER_LEVER, ObjectID.ELEMENTAL_WORKSHOP_AIR_LEVER,
		ObjectID.MM_BUNKER_LEVER, ObjectID.HAUNTEDMINE_POINT_LEVER1,
		ObjectID.HAUNTEDMINE_POINT_LEVER2, ObjectID.HAUNTEDMINE_POINT_LEVER3,
		ObjectID.HAUNTEDMINE_POINT_LEVER4, ObjectID.HAUNTEDMINE_POINT_LEVER5,
		ObjectID.HAUNTEDMINE_POINT_LEVER6, ObjectID.HAUNTEDMINE_POINT_LEVER7,
		ObjectID.HAUNTEDMINE_POINT_LEVER8, ObjectID.HAUNTEDMINE_POINT_LEVER_FLOODED9,
		ObjectID.HAUNTEDMINE_POINT_LEVER_FLOODED10, ObjectID.HAUNTEDMINE_POINT_LEVER_FLOODED11,
		34846),

	/** 2005 def 3242 "Lever", mesh 1796. */
	CLASSIC_LEVER_1796(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1796}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.UPASS_LEVER_DOWN, ObjectID.HAUNTEDMINE_POINT_LEVER_INACTIVE, 34845),

	/** 2005 def 2794 "Lever", mesh 2108. */
	CLASSIC_LEVER_2108(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2108}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WATCHLEVERUP),

	/** 2005 def 4940 "Lift", mesh 4896. */
	CLASSIC_LIFT_4896(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4896}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.LIFT_BACK),

	/** 2005 def 881 "Manhole", mesh 1507. */
	CLASSIC_MANHOLE_1507(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1507}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MANHOLECLOSED, ObjectID.PLAGUEMANHOLECLOSED, ObjectID.PISCQUEST_MANHOLE_CLOSED),

	/** 2005 def 882 "Manhole", mesh 1543, intact in the live cache. */
	CLASSIC_MANHOLE_1543(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1543}, 0, 0, -1, Turn.NONE,
		new short[]{49}, new short[]{37},
		ObjectID.MANHOLEOPEN, ObjectID.PISCQUEST_MANHOLE_OPEN),

	/** 2005 def 2545 "Manhole cover", mesh 1507. */
	CLASSIC_MANHOLE_COVER_1507(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1507}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.PLAGUEMANHOLECOVER),

	/** 2005 def 1998 "Rope", mesh 1760. */
	CLASSIC_ROPE_1760(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1760}, 0, 0, -1, Turn.HALF,
		new short[]{}, new short[]{},
		ObjectID.CROSSING_ROPE_WATERFALL_QUEST),

	/** 2005 def 3762 "Secret Door", mesh 3806. */
	CLASSIC_SECRET_DOOR_3806(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{3806}, 40, 40, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TROLL_STRONGHOLD_ENTRANCE),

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

	/** 2005 def 3415 "Staircase", mesh 1257, intact in the live cache. */
	CLASSIC_STAIRCASE_1257(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1257}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ELEMENTAL_WORKSHOP_SPIRALSTAIRSTOP),

	/** 2005 def 4414 "Staircase", mesh 4428. */
	CLASSIC_STAIRCASE_4428(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4428}, 0, 0, -1, Turn.NONE,
		new short[]{10334}, new short[]{49},
		ObjectID.CASTLEWARS_OUTSIDESTAIRS),

	/** 2005 def 4417 "Staircase", mesh 4428. */
	CLASSIC_STAIRCASE_4428_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4428}, 0, 0, -1, Turn.NONE,
		new short[]{23, 8076}, new short[]{35, 7717},
		ObjectID.CASTLEWARS_OUTSIDESTAIRS_SARADOMIN,
		ObjectID.CASTLEWARS_OUTSIDESTAIRS_SARADOMIN_LINKED,
		ObjectID.CASTLEWARS_AREANA_STAIRENTRANCE_SARADOMIN),

	/** 2005 def 4418 "Staircase", mesh 4428. */
	CLASSIC_STAIRCASE_4428_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{4428}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.CASTLEWARS_OUTSIDESTAIRS_ZAMORAK,
		ObjectID.CASTLEWARS_OUTSIDESTAIRS_ZAMORAK_LINKED),

	/** 2005 def 54 "Stairs", mesh 1176. */
	CLASSIC_STAIRS_1176(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1176}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TUNNELSTAIRS, ObjectID.TUNNELSTAIRS2, ObjectID.TOTEMTRAPSTAIRS,
		ObjectID.HAZEELCULTSTAIRS),

	/** 2005 def 96 "Stairs", mesh 1176. */
	CLASSIC_STAIRS_1176_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1176}, 0, 0, -1, Turn.NONE,
		new short[]{49, 37, 7064}, new short[]{8, 24, 7050},
		ObjectID.IKOV_DARKSTAIRS),

	/** 2005 def 55 "Stairs", mesh 1268, intact in the live cache. */
	CLASSIC_STAIRS_1268(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{1268}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TUNNELSTAIRSTOP, ObjectID.TUNNELSTAIRSTOP2),

	/** 2005 def 4923 "Stairs", mesh 4878, intact in the live cache. */
	CLASSIC_STAIRS_4878(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4878}, 0, 0, -1, Turn.NONE,
		new short[]{6689, 6932}, new short[]{7851, 6689},
		ObjectID.HAUNTEDMINE_MAIN_ENTRANCE_INSIDE, ObjectID.LOTR_MAIN_ENTRANCE_INSIDE),

	/** 2005 def 4973 "Stairs", mesh 4878, intact in the live cache. */
	CLASSIC_STAIRS_4878_2(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{4878}, 0, 0, -1, Turn.NONE,
		new short[]{6689}, new short[]{7851},
		ObjectID.HAUNTEDMINE_LIGHT_STAIRS_BOTTOM),

	/** 2005 def 3771 "Stronghold", mesh 3798, intact in the live cache. */
	CLASSIC_STRONGHOLD_3798(Source.LIVE_CACHE, Placement.GAME_OBJECT, new int[]{3798}, 30, 30, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.TROLL_STRONGHOLD_DOOR),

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

	/** 2005 def 2449 "Daconia rocks", mesh 1390. */
	CLASSIC_DACONIA_ROCKS_1390(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1390}, 0, 0, -1, Turn.NONE,
		new short[]{24}, new short[]{-24296},
		ObjectID.GRANDTREE_DACONIAROCKS1),

	/** 2005 def 2450 "Daconia rocks", mesh 1391. */
	CLASSIC_DACONIA_ROCKS_1391(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{24}, new short[]{-24296},
		ObjectID.GRANDTREE_DACONIAROCKS2),

	/** 2005 def 1287 "Dead tree", mesh 1621. */
	CLASSIC_DEAD_TREE_1621(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1621}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DEADTREE2_WEB_R),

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

	/** 2005 def 300 "Haystack", mesh 1455. */
	CLASSIC_HAYSTACK_1455(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1455}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.HAYSTACK3, ObjectID.DRILL_HAYSTACK3, 51661),

	/** 2005 def 1322 "Hollow tree", mesh 1583. */
	CLASSIC_HOLLOW_TREE_1583(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1583}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.HOLLOWTREE),

	/** 2005 def 2892 "Jungle Bush", mesh 1618. */
	CLASSIC_JUNGLE_BUSH_1618(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1618}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.KHARAZI_JUNGLE_PLANT1, ObjectID.MM_PLANT_KHARAZI_JUNGLE_PLANT1),

	/** 2005 def 2893 "Jungle Bush", mesh 1618. */
	CLASSIC_JUNGLE_BUSH_1618_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1618}, 0, 0, -1, Turn.NONE,
		new short[]{17304}, new short[]{22447},
		ObjectID.KHARAZI_JUNGLE_PLANT2, ObjectID.MM_PLANT_KHARAZI_JUNGLE_PLANT2),

	/** 2005 def 1398 "Jungle plant", mesh 1618. */
	CLASSIC_JUNGLE_PLANT_1618(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1618}, 0, 0, -1, Turn.NONE,
		new short[]{17304}, new short[]{22447},
		ObjectID.GREENER_JUNGLE2, ObjectID.ZQ_DOORBLOCK_JUNGLE2),

	/** 2005 def 2244 "Jungle plant", mesh 1618. */
	CLASSIC_JUNGLE_PLANT_1618_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1618}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ZQ_DOORBLOCK_JUNGLE1, ObjectID.MM_JUNGLE_PLANT_MISC2),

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

	/** 2005 def 1165 "Mushroom", mesh 1579. */
	CLASSIC_MUSHROOM_1579(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1579}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MUSHROOM2),

	/** 2005 def 1167 "Mushroom", mesh 1579. */
	CLASSIC_MUSHROOM_1579_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1579}, 0, 0, -1, Turn.NONE,
		new short[]{2857, 7283, 6371}, new short[]{2332, 8381, 9641},
		ObjectID.MUSHROOM2_DARK),

	/** 2005 def 3912 "Mushroom", mesh 1579. */
	CLASSIC_MUSHROOM_1579_3(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1579}, 0, 0, -1, Turn.NONE,
		new short[]{2857, 10378}, new short[]{-32323, -22405},
		ObjectID.REGICIDE_MUSHROOM2),

	/** 2005 def 1169 "Mushroom", mesh 1646. */
	CLASSIC_MUSHROOM_1646(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1646}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.MUSHROOM2_LARGE),

	/** 2005 def 3914 "Mushroom", mesh 1646. */
	CLASSIC_MUSHROOM_1646_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1646}, 0, 0, -1, Turn.NONE,
		new short[]{2857, 10378}, new short[]{-32323, -22405},
		ObjectID.REGICIDE_MUSHROOM2_LARGE),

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

	/** 2005 def 2835 "Rock", mesh 1390. */
	CLASSIC_ROCK_1390(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1390}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DARKCAVEROCK),

	/** 2005 def 2694 "Rock", mesh 1391. */
	CLASSIC_ROCK_1391(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{24}, new short[]{7721},
		ObjectID.TTCELLCLIMBROCK1, ObjectID.TTCELLCLIMBROCK3, ObjectID.TOURTRAP_QIP_CLIMB_ROCK_2,
		ObjectID.TOURTRAP_QIP_CLIMB_ROCK_3),

	/** 2005 def 2836 "Rock", mesh 1391. */
	CLASSIC_ROCK_1391_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.DARKCAVEROCK2),

	/** 2005 def 12 "Rock pile", mesh 1391. */
	CLASSIC_ROCK_PILE_1391(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{24}, new short[]{7721},
		ObjectID.MCANNONROCK),

	/** 2005 def 1185 "Rockery", mesh 1711. */
	CLASSIC_ROCKERY_1711(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1711}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ROCKERY, ObjectID.TREASUREFLOWER),

	/** 2005 def 2257 "Rocks", mesh 1390. */
	CLASSIC_ROCKS_1390(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1390}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ZQ_RASHROCKS, ObjectID.NEWBIEROCKS1, ObjectID.ROCKS1, ObjectID.PUNISHROCKS_NO_ORE,
		37946),

	/** 2005 def 2962 "Rocks", mesh 1391. */
	CLASSIC_ROCKS_1391(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.VIYCAVES_CLIMBROCK1, ObjectID.VIYCAVES_CLIMBROCK2, ObjectID.VIYCAVES_CLIMBROCK3,
		ObjectID.ROCKS2),

	/** 2005 def 2959 "Rocky Ledge", mesh 1391. */
	CLASSIC_ROCKY_LEDGE_1391(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1391}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ROCKY_LEDGE, ObjectID.ROCKY_LEDGE1, ObjectID.ROCKY_LEDGE2),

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

	/** 2005 def 2447 "Tree", mesh 2013. */
	CLASSIC_TREE_2013(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2013}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GRANDTREE_CLIMBTREE, ObjectID.MM2_GLOUGH_BRANCH_DOWN),

	/** 2005 def 2448 "Tree", mesh 2024. */
	CLASSIC_TREE_2024(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{2024}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.GRANDTREE_DOWNTREE, ObjectID.MM2_DOWNTREE_SEARCHABLE),

	/** 2005 def 3892 "Tree", mesh 3943. */
	CLASSIC_TREE_3943(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{3943}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.REGICIDE_TREE_FALLEN),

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

	/** 2005 def 1329 "Tropical leaves", mesh 1706. */
	CLASSIC_TROPICAL_LEAVES_1706(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1706}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.BAMBOO_TREE_TOP),

	/** 2005 def 4848 "Tropical Leaves", mesh 1706. */
	CLASSIC_TROPICAL_LEAVES_1706_2(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1706}, 0, 0, -1, Turn.NONE,
		new short[]{6707, 6585, 15919}, new short[]{6703, 5673, 14876},
		ObjectID.MM_BAMBOO_TREE_TOP),

	/** 2005 def 1175 "Waterlily", mesh 1703. */
	CLASSIC_WATERLILY_1703(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1703}, 50, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WATERLILY1),

	/** 2005 def 1176 "Waterlily", mesh 1704. */
	CLASSIC_WATERLILY_1704(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1704}, 50, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WATERLILY2),

	/** 2005 def 1177 "Waterlily", mesh 1705. */
	CLASSIC_WATERLILY_1705(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1705}, 50, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WATERLILY3),

	/** 2005 def 2234 "Well stacked rocks", mesh 1390. */
	CLASSIC_WELL_STACKED_ROCKS_1390(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1390}, 0, 0, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.ZQROCKS),

	/** 2005 def 313 "Wheat", mesh 1586. */
	CLASSIC_WHEAT_1586(Source.BUNDLE, Placement.GAME_OBJECT, new int[]{1586}, 10, 100, -1, Turn.NONE,
		new short[]{}, new short[]{},
		ObjectID.WHEAT);
	// END GENERATED SCENERY

	// BEGIN GENERATED SCENERY SETS
	/** The generated furniture scenery. */
	static final Set<RetroScenery> CLASSIC_FURNITURE = Collections.unmodifiableSet(EnumSet.range(CLASSIC_AN_EXPERIMENTAL_ANVIL_1251, CLASSIC_WORKBENCH_3462));

	/** The generated access scenery. */
	static final Set<RetroScenery> CLASSIC_ACCESS = Collections.unmodifiableSet(EnumSet.range(CLASSIC_CART_TUNNEL_4887, CLASSIC_STRONGHOLD_3798));

	/** The generated nature scenery. */
	static final Set<RetroScenery> CLASSIC_NATURE = Collections.unmodifiableSet(EnumSet.range(CLASSIC_BANANA_TREE_1630, CLASSIC_WHEAT_1586));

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

	/** How a scenery object sits in the scene, which decides how its stand-in is placed. */
	enum Placement
	{
		/** On a wall, placement types 4-8. */
		WALL_DECORATION,
		/** Standing on its tiles, placement types 10 and 11. */
		GAME_OBJECT
	}

	private static final Map<Integer, RetroScenery> BY_OBJECT_ID = new HashMap<>();

	static
	{
		for (RetroScenery scenery : values())
		{
			for (int objectId : scenery.objectIds)
			{
				RetroScenery previous = BY_OBJECT_ID.put(objectId, scenery);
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
		if (recolorFind.length != recolorReplace.length)
		{
			throw new IllegalArgumentException(recolorFind.length + " colours to find for " + recolorReplace.length + " replacements");
		}

		this.source = source;
		this.placement = placement;
		this.meshId = meshIds[0];
		this.meshIds = meshIds;
		this.turn = turn;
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
		return BY_OBJECT_ID.get(objectId);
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
		RetroScenery scenery = forObject(object.getId());
		if (scenery == null)
		{
			return null;
		}

		switch (scenery.placement)
		{
			case WALL_DECORATION:
				return object instanceof DecorativeObject
					&& RetroDecorController.isSupportedType(ObjectPlacement.type(((DecorativeObject) object).getConfig()))
					? scenery : null;
			case GAME_OBJECT:
				if (!(object instanceof GameObject))
				{
					return null;
				}
				int type = ObjectPlacement.type(((GameObject) object).getConfig());
				return type == ObjectPlacement.TYPE_CENTREPIECE || type == ObjectPlacement.TYPE_DIAGONAL_CENTREPIECE
					? scenery : null;
			default:
				return null;
		}
	}
}
