package com.chompytracker;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.util.ColorUtil;

@ConfigGroup(ChompyTrackerConfig.CONFIG_GROUP)
public interface ChompyTrackerConfig extends Config
{
	String CONFIG_GROUP = "chompytracker";

	// Sections

	@ConfigSection(
		name = "General",
		description = "",
		position = 0
	)
	String SECTION_GENERAL = "general";

	@ConfigSection(
		name = "Colors",
		description = "",
		position = 1
	)
	String SECTION_COLORS = "colors";

	// General

	@ConfigItem(
		name = "Tracker Overlay",
		description = "Display tracker overlay." +
			"<br>Shift right-click overlay to reset.",
		position = 0,
		keyName = "trackerOverlay",
		section = SECTION_GENERAL
	)
	default boolean trackerOverlay()
	{
		return true;
	}

	@ConfigItem(
		name = "Highlight Chompies",
		description = "Highlight outlines of chompies.",
		position = 1,
		keyName = "highlightChompies",
		section = SECTION_GENERAL
	)
	default boolean highlightChompies()
	{
		return true;
	}

	@ConfigItem(
		name = "Chompy Tick Count",
		description = "Overlay tick count on chompies.",
		position = 2,
		keyName = "chompyTickCount",
		section = SECTION_GENERAL
	)
	default boolean chompyTickCount()
	{
		return true;
	}

	@ConfigItem(
		name = "Hide Dead Chompies",
		description = "Hides dead chompies.",
		position = 3,
		keyName = "hideDeadChompies",
		section = SECTION_GENERAL
	)
	default boolean hideDeadChompies()
	{
		return false;
	}

	@ConfigItem(
		name = "Highlight Swamp Toads",
		description = "Highlight clickboxes of swamp toads.",
		position = 4,
		keyName = "highlightSwampToads",
		section = SECTION_GENERAL
	)
	default boolean highlightToads()
	{
		return true;
	}

	@ConfigItem(
		name = "Highlight Bloated Toads",
		description = "Highlight tiles of bloated toads.",
		position = 5,
		keyName = "highlightBloatedToads",
		section = SECTION_GENERAL
	)
	default boolean highlightBloatedToads()
	{
		return true;
	}

	@ConfigItem(
		name = "Bloated Toad Tick Count",
		description = "Overlay tick count on bloated toads.",
		position = 6,
		keyName = "bloatedToadTickCount",
		section = SECTION_GENERAL
	)
	default TickMode bloatedToadTickCount()
	{
		return TickMode.OFF;
	}

	@ConfigItem(
		name = "Hide Bloated Toads",
		description = "Hides bloated toads.",
		position = 7,
		keyName = "hideBloatedToads",
		section = SECTION_GENERAL
	)
	default boolean hideBloatedToads()
	{
		return false;
	}

	@ConfigItem(
		name = "Hide Bloated Toad Explosion",
		description = "Hides bloated toad explosion animation.",
		position = 8,
		keyName = "hideBloatedToadExplosion",
		section = SECTION_GENERAL
	)
	default boolean hideBloatedToadExplosion()
	{
		return false;
	}

	@ConfigItem(
		name = "Remove Hint Arrow",
		description = "Removes the hint arrow over chompies.",
		position = 9,
		keyName = "removeHintArrow",
		section = SECTION_GENERAL
	)
	default boolean removeHintArrow()
	{
		return false;
	}

	@ConfigItem(
		name = "Remove Overhead Text",
		description = "Remove overhead text from player and npcs.",
		position = 10,
		keyName = "removeOverheadText",
		section = SECTION_GENERAL
	)
	default boolean removeOverheadText()
	{
		return false;
	}

	// Colors

	@ConfigItem(
		name = "Chompies",
		description = "Color of chompy bird highlight.",
		position = 0,
		keyName = "colorChompyHighlight",
		section = SECTION_COLORS
	)
	default Color colorChompyHighlight()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		name = "Swamp Toad",
		description = "Color of swamp toad highlight.",
		position = 1,
		keyName = "colorSwampToadHighlight",
		section = SECTION_COLORS
	)
	default Color colorSwampToadHighlight()
	{
		return ColorUtil.fromHex("#28A87E");
	}

	@ConfigItem(
		name = "Bloated Toad",
		description = "Color of bloated toad highlight.",
		position = 2,
		keyName = "colorBloatedToadHighlight",
		section = SECTION_COLORS
	)
	default Color colorBloatedToadHighlight()
	{
		return ColorUtil.fromHex("#A82828");
	}

	@ConfigItem(
		name = "Hover",
		description = "Color of hover or interacting highlight.",
		position = 3,
		keyName = "colorHoverHighlight",
		section = SECTION_COLORS
	)
	default Color colorHoverHighlight()
	{
		return Color.MAGENTA;
	}

	enum TickMode
	{
		OFF,
		TOTAL,
		INTERVAL
	}
}
