package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import ch.njol.util.coll.CollectionUtils;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

@Name("Player's Respawn Location")
@Description("""
		Returns the respawn location of a player.
		If the 'safe' option is used when setting the location, only valid respawn location will be accepted.
		NOTE: Offline players can not have their respawn location changed, only online players.
	""")
@Example("""
	if respawn location of player exists:
		teleport player the the player's respawn location
    else:
    	teleport the player to the world's spawn point
    """)
@Example("""
	set the respawn location of player to spawn location of world("world") # always sets the location
	set the safe respawn location of player to spawn location of world("world") # will do nothing if location is unsafe.
    """)
@Since("2.0, 2.7 (offlineplayers, safe bed)")
public class ExprRespawnLocation extends SimplePropertyExpression<OfflinePlayer, Location> {

	static {
		register(ExprRespawnLocation.class, Location.class, "[(safe:(safe|valid)|(unsafe|invalid))] (respawn location[s]|bed:bed[s] [location[s]])", "offlineplayers");
	}

	private boolean isSafe;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		isSafe = parseResult.hasTag("safe");
		setExpr((Expression<? extends OfflinePlayer>) exprs[0]);
		if (parseResult.hasTag("bed"))
			Skript.warning("Using 'bed' instead of 'respawn location' is deprecated, as this expression refers to more than just bed respawns.");
		return true;
	}

	@Override
	public @Nullable Location convert(OfflinePlayer player) {
		return player.getRespawnLocation();
	}
	
	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		return mode == ChangeMode.SET || mode == ChangeMode.DELETE ? CollectionUtils.array(Location.class) : null;
	}
	
	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		Location loc = delta == null ? null : (Location) delta[0];
		for (OfflinePlayer offlinePlayer : getExpr().getArray(event)) {
			Player player = offlinePlayer.getPlayer();
			if (player != null) // is online
				player.setRespawnLocation(loc, !isSafe);
		}
	}

	@Override
	public Class<? extends Location> getReturnType() {
		return Location.class;
	}

	@Override
	protected String getPropertyName() {
		return "respawn location";
	}
	
}
