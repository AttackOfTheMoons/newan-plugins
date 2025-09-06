package com.chompytracker;

import com.chompytracker.ChompyTrackerConfig.TickMode;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Stroke;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.gameval.AnimationID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;
import net.runelite.client.util.ColorUtil;

@Singleton
class ChompySceneOverlay extends Overlay
{
	private final Stroke STROKE = new BasicStroke(1);

	private final Client client;
	private final ChompyTrackerConfig config;
	private final ChompyTrackerPlugin plugin;
	private final ModelOutlineRenderer modelOutlineRenderer;

	@Inject
	ChompySceneOverlay(
		final Client client,
		final ChompyTrackerConfig config,
		final ChompyTrackerPlugin plugin,
		final ModelOutlineRenderer modelOutlineRenderer)
	{
		this.client = client;
		this.config = config;
		this.plugin = plugin;
		this.modelOutlineRenderer = modelOutlineRenderer;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(final Graphics2D graphics)
	{
		if (config.highlightChompies())
		{
			renderChompyHighlight();
		}

		if (config.highlightBloatedToads())
		{
			renderBloatedToadHighlight(graphics);
		}

		if (config.highlightToads())
		{
			renderToadHighlight(graphics);
		}

		if (config.bloatedToadTickCount() != TickMode.OFF)
		{
			renderBloatedToadTickCount(graphics);
		}

		if (config.chompyTickCount())
		{
			renderChompyTickCount(graphics);
		}

		return null;
	}

	private void renderChompyHighlight()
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

			modelOutlineRenderer.drawOutline(npc, 2, client.getLocalPlayer().getInteracting() == npc ?
				config.colorHoverHighlight() : config.colorChompyHighlight(), 2);
		}
	}

	private void renderBloatedToadHighlight(final Graphics2D graphics)
	{
		final var npcs = plugin.getBloatedToads();
		if (npcs.isEmpty())
		{
			return;
		}

		for (final var npc : npcs)
		{
			final var shape = npc.getCanvasTilePoly();
			if (shape == null)
			{
				continue;
			}

			graphics.setStroke(STROKE);
			graphics.setColor(config.colorBloatedToadHighlight());
			graphics.draw(shape);

			graphics.setColor(ColorUtil.colorWithAlpha(config.colorBloatedToadHighlight(), 32));
			graphics.fill(shape);
		}
	}

	private void renderToadHighlight(final Graphics2D graphics)
	{
		final var npcs = plugin.getToads();
		if (npcs.isEmpty())
		{
			return;
		}

		for (final var npc : npcs)
		{
			final var lp = npc.getLocalLocation();
			if (lp == null)
			{
				return;
			}

			final var shape = Perspective.getClickbox(client, npc.getModel(), npc.getCurrentOrientation(), lp.getX(), lp.getY(),
				Perspective.getTileHeight(client, lp, npc.getWorldView().getPlane()));
			if (shape == null)
			{
				return;
			}

			final Color outlineColor;
			final Color fillColor;

			if (client.getLocalPlayer().getInteracting() == npc || npc.getAnimation() == AnimationID.CHOMPY_TOAD_INFLATE)
			{
				outlineColor = config.colorHoverHighlight();
			}
			else
			{
				final var point = client.getMouseCanvasPosition();
				final boolean mouseover = shape.contains(point.getX(), point.getY());

				if (mouseover)
				{
					outlineColor = config.colorHoverHighlight();
				}
				else
				{
					outlineColor = config.colorSwampToadHighlight();
				}
			}

			fillColor = ColorUtil.colorWithAlpha(outlineColor, 16);

			graphics.setColor(outlineColor);
			graphics.setStroke(STROKE);
			graphics.draw(shape);

			graphics.setColor(fillColor);
			graphics.fill(shape);
		}
	}

	private void renderBloatedToadTickCount(final Graphics2D graphics)
	{
		final var npcs = plugin.getBloatedToads();
		if (npcs.isEmpty())
		{
			return;
		}

		final var npcTickCounts = plugin.getTicksByIndex();

		for (final var npc : npcs)
		{
			int ticks = npcTickCounts.get(npc.getIndex());
			if (ticks <= 0)
			{
				continue;
			}

			final var color = ticks <= 24 ? Color.LIGHT_GRAY : Color.WHITE;

			if (config.bloatedToadTickCount() == TickMode.INTERVAL)
			{
				ticks = ticks % 25;
			}

			final String text = String.valueOf(ticks);
			final var point = npc.getCanvasTextLocation(graphics, text, 0);
			if (point == null)
			{
				continue;
			}

			OverlayUtil.renderTextLocation(graphics, point, text, color);
		}
	}

	private void renderChompyTickCount(final Graphics2D graphics)
	{
		final var npcs = plugin.getChompies();
		if (npcs.isEmpty())
		{
			return;
		}

		final var npcTickCounts = plugin.getTicksByIndex();

		for (final var npc : npcs)
		{
			if (ChompyTrackerPlugin.isDead(npc))
			{
				continue;
			}

			final int ticks = npcTickCounts.get(npc.getIndex());
			if (ticks == 0)
			{
				continue;
			}

			final String text = String.valueOf(ticks);
			final var point = npc.getCanvasTextLocation(graphics, text, npc.getLogicalHeight() + 40);
			if (point == null)
			{
				continue;
			}

			final Color color = ticks < 25 ? Color.RED : ticks < 50 ? Color.ORANGE : Color.GREEN;
			OverlayUtil.renderTextLocation(graphics, point, text, color);
		}
	}
}
