package com.chompytracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

@Singleton
class ChompyWidgetOverlay extends Overlay
{
	private static final int MINIMAP_DOT_RADIUS = 4;

	private final ChompyTrackerPlugin plugin;
	private final ChompyTrackerConfig config;

	@Inject
	ChompyWidgetOverlay(final ChompyTrackerPlugin plugin, final ChompyTrackerConfig config)
	{
		this.plugin = plugin;
		this.config = config;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(final Graphics2D graphics)
	{
		if (config.highlightChompies())
		{
			renderChompyMinimap(graphics);
		}

		return null;
	}

	private void renderChompyMinimap(final Graphics2D graphics)
	{
		final var npcs = plugin.getChompies();
		if (npcs.isEmpty())
		{
			return;
		}

		for (final var npc : npcs)
		{
			if (ChompyTrackerPlugin.isDead(npc))
			{
				continue;
			}

			final var point = npc.getMinimapLocation();
			if (point == null)
			{
				continue;
			}

			graphics.setColor(Color.BLACK);
			graphics.fillOval(point.getX() - MINIMAP_DOT_RADIUS / 2, point.getY() - MINIMAP_DOT_RADIUS / 2 + 1, MINIMAP_DOT_RADIUS, MINIMAP_DOT_RADIUS);
			graphics.setColor(config.colorChompyHighlight());
			graphics.fillOval(point.getX() - MINIMAP_DOT_RADIUS / 2, point.getY() - MINIMAP_DOT_RADIUS / 2, MINIMAP_DOT_RADIUS, MINIMAP_DOT_RADIUS);
		}
	}
}
