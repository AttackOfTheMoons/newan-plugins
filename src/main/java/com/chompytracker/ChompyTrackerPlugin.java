package com.chompytracker;

import com.google.inject.Provides;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Renderable;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.callback.Hooks;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Chompy Tracker",
	description = "Track and highlight chompies.",
	tags = {"chompy", "tracker", "bird", "hunting"}
)
public class ChompyTrackerPlugin extends Plugin
{
	private static final Collection<Integer> REGION_IDS = Set.of(9263, 9519, 10030, 10286);
	private static final Pattern PATTERN_RANK = Pattern.compile("~ You're an? (.+)! ~");

	private static final int TICK_COUNT_CHOMPY = 103;
	private static final int TICK_COUNT_CHOMPY_EXTEND = 4;
	private static final int TICK_COUNT_BLOATED_TOAD = 101;

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private Hooks hooks;
	@Inject
	private ChompyTrackerConfig config;
	@Inject
	private OverlayManager overlayManager;
	@Inject
	private ChompySceneOverlay sceneOverlay;
	@Inject
	private ChompyWidgetOverlay widgetOverlay;
	@Inject
	private ChompyOverlayPanel panelOverlay;

	private final Hooks.RenderableDrawListener drawListener = this::shouldDraw;

	@Getter(AccessLevel.PACKAGE)
	private final Set<NPC> chompies = new HashSet<>();
	@Getter(AccessLevel.PACKAGE)
	private final Set<NPC> toads = new HashSet<>();
	@Getter(AccessLevel.PACKAGE)
	private final Set<NPC> bloatedToads = new HashSet<>();
	@Getter(AccessLevel.PACKAGE)
	private final Map<Integer, Integer> ticksByIndex = new HashMap<>();

	private boolean enabled;

	@Provides
	ChompyTrackerConfig provideConfig(final ConfigManager configManager)
	{
		return configManager.getConfig(ChompyTrackerConfig.class);
	}

	@Override
	protected void startUp()
	{
		clientThread.invokeLater(() -> {
			if (client.getGameState() == GameState.LOGGED_IN && inRegion())
			{
				init();
			}
		});
	}

	private void init()
	{
		enabled = true;

		hooks.registerRenderableDrawListener(drawListener);

		overlayManager.add(sceneOverlay);
		overlayManager.add(widgetOverlay);
		overlayManager.add(panelOverlay);
	}

	@Override
	protected void shutDown()
	{
		enabled = false;

		hooks.unregisterRenderableDrawListener(drawListener);

		overlayManager.remove(sceneOverlay);
		overlayManager.remove(widgetOverlay);
		overlayManager.remove(panelOverlay);

		panelOverlay.reset();

		chompies.clear();
		toads.clear();
		bloatedToads.clear();
		ticksByIndex.clear();
	}

	@Subscribe
	public void onGameStateChanged(final GameStateChanged event)
	{
		final var gameState = event.getGameState();

		switch (gameState)
		{
			case LOGGED_IN:
				if (inRegion())
				{
					if (!enabled)
					{
						init();
					}
				}
				else
				{
					if (enabled)
					{
						shutDown();
					}
				}
				break;
			case LOGIN_SCREEN:
			case HOPPING:
				if (enabled)
				{
					shutDown();
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onGameTick(final GameTick event)
	{
		if (!enabled)
		{
			return;
		}

		if (config.removeHintArrow() && client.hasHintArrow())
		{
			final var npc = client.getHintArrowNpc();
			if (npc != null && npc.getId() == NpcID.CHOMPYBIRD)
			{
				client.clearHintArrow();
			}
		}

		if (!ticksByIndex.isEmpty())
		{
			ticksByIndex.entrySet().removeIf(e -> {
				e.setValue(e.getValue() - 1);
				if (e.getValue() <= 0)
				{
					final int index = e.getKey();
					chompies.removeIf(n -> n.getIndex() == index);
					bloatedToads.removeIf(n -> n.getIndex() == index);
					return true;
				}
				return false;
			});
		}
	}

	@Subscribe
	public void onNpcSpawned(final NpcSpawned event)
	{
		if (!enabled)
		{
			return;
		}

		final var npc = event.getNpc();

		switch (npc.getId())
		{
			case NpcID.CHOMPYBIRD:
				chompies.add(npc);
				ticksByIndex.putIfAbsent(npc.getIndex(), TICK_COUNT_CHOMPY);
				break;
			case NpcID.TOAD:
				toads.add(npc);
				break;
			case NpcID.BLOATED_TOAD:
				bloatedToads.add(npc);
				ticksByIndex.putIfAbsent(npc.getIndex(), TICK_COUNT_BLOATED_TOAD);
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onNpcDespawned(final NpcDespawned event)
	{
		if (!enabled)
		{
			return;
		}

		final var npc = event.getNpc();

		switch (npc.getId())
		{
			case NpcID.CHOMPYBIRD:
			case NpcID.CHOMPYBIRD_DEAD:
				chompies.remove(npc);
				break;
			case NpcID.TOAD:
				toads.remove(npc);
				break;
			case NpcID.BLOATED_TOAD:
				bloatedToads.remove(npc);
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onNpcChanged(final NpcChanged event)
	{
		if (!enabled)
		{
			return;
		}

		final var npc = event.getNpc();
		if (chompies.remove(npc))
		{
			ticksByIndex.remove(npc.getIndex());
		}
	}

	@Subscribe
	public void onActorDeath(final ActorDeath event)
	{
		if (!enabled)
		{
			return;
		}

		final var actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}

		final var npc = (NPC) actor;
		if (chompies.remove(npc))
		{
			ticksByIndex.remove(npc.getIndex());
		}
	}

	@Subscribe
	public void onAnimationChanged(final AnimationChanged event)
	{
		if (!enabled)
		{
			return;
		}

		final var actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}

		final var npc = (NPC) actor;
		switch (npc.getAnimation())
		{
			case AnimationID.CHOMPY_UPDATE_ATTACK:
				ticksByIndex.computeIfPresent(npc.getIndex(), (k, ticks) -> ticks + TICK_COUNT_CHOMPY_EXTEND);
				break;
			case AnimationID.CHOMPY_UPDATE_DEATH:
			case AnimationID.CHOMPY_UPDATE_PERMADEATH:
				if (chompies.remove(npc))
				{
					ticksByIndex.remove(npc.getIndex());
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onGraphicsObjectCreated(final GraphicsObjectCreated event)
	{
		if (!enabled || !config.hideBloatedToadExplosion())
		{
			return;
		}

		final var gfxObj = event.getGraphicsObject();
		if (gfxObj.getId() == SpotanimID.CHOMPY_TOAD_EXPLODING)
		{
			gfxObj.setFinished(true);
		}
	}

	@Subscribe
	public void onChatMessage(final ChatMessage event)
	{
		if (!enabled)
		{
			return;
		}

		final String msg;

		switch (event.getType())
		{
			case GAMEMESSAGE:
				msg = event.getMessage();
				if (msg.startsWith("You've scratched"))
				{
					final String count = msg.replaceAll("[^0-9]", "");
					if (count.isBlank())
					{
						return;
					}

					panelOverlay.setTotalKills(Integer.parseInt(count));
				}
				else if (msg.startsWith("~ You're"))
				{
					final var matcher = PATTERN_RANK.matcher(msg);
					if (matcher.matches())
					{
						panelOverlay.setRank(matcher.group(1));
					}
				}
				break;
			case SPAM:
				msg = event.getMessage();
				if (msg.startsWith("You scratch"))
				{
					panelOverlay.updateKills();
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onOverheadTextChanged(final OverheadTextChanged event)
	{
		if (!enabled || !config.removeOverheadText())
		{
			return;
		}

		final var actor = event.getActor();

		if (actor == client.getLocalPlayer())
		{
			final var txt = event.getOverheadText();
			if (txt.equals("Come here toady!") || txt.equals("Free the fatsy toady!"))
			{
				client.getLocalPlayer().setOverheadText("");
			}
			return;
		}

		if (!(actor instanceof NPC))
		{
			return;
		}

		final var npc = (NPC) actor;
		switch (npc.getId())
		{
			case NpcID.CHOMPYBIRD:
			case NpcID.CHOMPYBIRD_DEAD:
			case NpcID.TOAD:
			case NpcID.BLOATED_TOAD:
				npc.setOverheadText("");
				break;
			default:
				break;
		}
	}

	private boolean inRegion()
	{
		final int regionID = WorldPoint.fromLocalInstance(client, client.getLocalPlayer().getLocalLocation()).getRegionID();
		return REGION_IDS.contains(regionID);
	}

	private boolean shouldDraw(final Renderable renderable, final boolean overheads)
	{
		if (renderable instanceof NPC)
		{
			final var npc = (NPC) renderable;
			switch (npc.getId())
			{
				case NpcID.CHOMPYBIRD:
				case NpcID.CHOMPYBIRD_DEAD:
					return !(isDead(npc) && config.hideDeadChompies());
				case NpcID.BLOATED_TOAD:
					return !config.hideBloatedToads();
				default:
					break;
			}
		}

		return true;
	}

	static boolean isDead(final NPC npc)
	{
		return npc.isDead() || npc.getId() == NpcID.CHOMPYBIRD_DEAD || npc.getAnimation() == AnimationID.CHOMPY_UPDATE_FLY_UP;
	}
}
