package com.chompytracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.time.Instant;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

@Singleton
class ChompyOverlayPanel extends OverlayPanel
{
	private static final Color WHITE = new Color(205, 214, 222);
	private static final Color GREEN = new Color(29, 243, 38);
	private static final Color RED = new Color(233, 50, 29);
	private static final Color BLACK = new Color(44, 42, 42);
	private static final Color BLUE = new Color(29, 158, 239);
	private static final Color YELLOW = new Color(194, 193, 24);

	private static final String TARGET = "Chompy Tracker";

	private final ChompyTrackerConfig config;

	private final LineComponent timeComponent;
	private final LineComponent killsComponent;
	private final LineComponent totalComponent;
	private final LineComponent kphComponent;
	private final LineComponent rankComponent;

	@Nullable
	@Getter(AccessLevel.PACKAGE)
	private Instant startTime;

	private long lastElapsed;

	@Getter(AccessLevel.PACKAGE)
	private int kills;
	@Getter(AccessLevel.PACKAGE)
	private int totalKills;

	@Inject
	ChompyOverlayPanel(final ChompyTrackerPlugin plugin, final ChompyTrackerConfig config)
	{
		super(plugin);

		this.config = config;

		panelComponent.setPreferredSize(new Dimension(175, 0));
		panelComponent.getChildren().add(TitleComponent.builder().text("Chompy Tracker").color(Color.CYAN).build());

		timeComponent = LineComponent.builder().left("Time:").build();
		killsComponent = LineComponent.builder().left("Kills:").build();
		kphComponent = LineComponent.builder().left("Kph:").rightColor(Color.ORANGE).build();
		totalComponent = LineComponent.builder().left("Total:").right("0").build();
		rankComponent = LineComponent.builder().left("Rank:").right("- check ogre bow to set -").rightColor(Color.MAGENTA).build();

		reset();

		panelComponent.getChildren().add(timeComponent);
		panelComponent.getChildren().add(killsComponent);
		panelComponent.getChildren().add(kphComponent);
		panelComponent.getChildren().add(totalComponent);
		panelComponent.getChildren().add(rankComponent);

		setClearChildren(false);

		addMenuEntry(MenuAction.RUNELITE_OVERLAY_CONFIG, OverlayManager.OPTION_CONFIGURE, TARGET);
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, "Reset", TARGET, me -> reset());

		setPosition(OverlayPosition.DYNAMIC);
		setMovable(true);
		setSnappable(true);

		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	@Override
	public Dimension render(final Graphics2D graphics)
	{
		if (!config.trackerOverlay())
		{
			return null;
		}

		if (startTime != null)
		{
			final long elapsed = Instant.now().getEpochSecond() - startTime.getEpochSecond();
			if (elapsed != lastElapsed)
			{
				timeComponent.setRight(formatElapsedTime(elapsed));
				final double hours = (double) elapsed / 3600;
				final int kph = (int) (kills / hours);
				kphComponent.setRight(Long.toString(kph));
				lastElapsed = elapsed;
			}
		}

		graphics.setFont(FontManager.getRunescapeSmallFont());
		return super.render(graphics);
	}

	void setTotalKills(final int count)
	{
		totalKills = count;
		totalComponent.setRight(String.valueOf(totalKills));
	}

	void updateKills()
	{
		killsComponent.setRight(String.valueOf(++kills));
		totalComponent.setRight(String.valueOf(++totalKills));
		if (startTime == null)
		{
			startTime = Instant.now();
		}
	}

	void setRank(final String rank)
	{
		rankComponent.setRight(rank);
		rankComponent.setRightColor(getRankColor(totalKills));
	}

	void reset()
	{
		startTime = null;
		lastElapsed = 0L;
		kills = 0;
		timeComponent.setRight("00:00");
		killsComponent.setRight("0");
		kphComponent.setRight("0");
	}

	private static String formatElapsedTime(final long elapsed)
	{
		final long hours = elapsed / 3600;
		final long minutes = (elapsed % 3600) / 60;
		final long seconds = elapsed % 60;

		final String str;

		if (hours > 0)
		{
			str = String.format("%02d:%02d:%02d", hours, minutes, seconds);
		}
		else
		{
			str = String.format("%02d:%02d", minutes, seconds);
		}

		return str;
	}

	private static Color getRankColor(final int rank)
	{
		if (rank >= 4000)
		{
			return YELLOW;
		}
		else if (rank >= 3000)
		{
			return BLUE;
		}
		else if (rank >= 2250)
		{
			return BLACK;
		}
		else if (rank >= 1700)
		{
			return RED;
		}
		else if (rank >= 1300)
		{
			return GREEN;
		}
		else if (rank >= 1000)
		{
			return WHITE;
		}
		else if (rank >= 700)
		{
			return YELLOW;
		}
		else if (rank >= 550)
		{
			return BLUE;
		}
		else if (rank >= 400)
		{
			return BLACK;
		}
		else if (rank >= 300)
		{
			return RED;
		}
		else if (rank >= 225)
		{
			return GREEN;
		}
		else if (rank >= 170)
		{
			return WHITE;
		}
		else if (rank >= 125)
		{
			return YELLOW;
		}
		else if (rank >= 95)
		{
			return BLUE;
		}
		else if (rank >= 70)
		{
			return BLACK;
		}
		else if (rank >= 50)
		{
			return RED;
		}
		else if (rank >= 40)
		{
			return GREEN;
		}
		else
		{
			return WHITE;
		}
	}
}
