package dev.cmplx.servertweaks.utils;

import org.bukkit.NamespacedKey;

import dev.cmplx.servertweaks.Main;

public class Keys {

	public static NamespacedKey newKey(String name) {
		return new NamespacedKey(Main.pluginRef, name);
	}

	public static final NamespacedKey
		PARTY = newKey("party"),
		STOP_AUTO_AFK = newKey("stop_auto_afk"),
		TOOL_STATS = newKey("tool_stats"),
		CHEST_ALLOWED_PLAYERS = newKey("chest_allowed_players"),
		CHEST_PIN = newKey("chest_pin"),
		TELEPORT_ANCHOR = newKey("teleport_anchor"),
		ARMORED_ELYTRA = newKey("armored_elytra"),
		DEBUG_STICK = newKey("debug_stick"),
		GPS_WAYPOINTS = newKey("gps_waypoints"),
		GPS_ENABLED = newKey("gps_enabled"),
		GPS_CURRENT_TRACKING = newKey("gps_current_tracking"),
		TIMBER = newKey("timber"),
		PICTURE_MAPS = newKey("picture_maps"),
		REFILLABLE_ROCKET = newKey("refillable_rocket"),
		REFILLABLE_ROCKET_CHARGES = newKey("refillable_rocket_charges"),
		SOULBOUND = newKey("soulbound"),
		SKULL_TEXTURE_ID = newKey("skull_texture_id"),
		GRAVE = newKey("grave"),
		GRAPPLING_HOOK = newKey("grappling_hook")
	;
}
