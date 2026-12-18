package dev.cmplx.servertweaks.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.metadata.Metadatable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import dev.cmplx.servertweaks.Config;
import dev.cmplx.servertweaks.Log;
import dev.cmplx.servertweaks.Main;
import dev.cmplx.servertweaks.i18n;

public class Util {

	// private static Object minecraftServer;
	private static Method recentTps;
	private static Scoreboard globalScoreboard;

	private static List<Field> configFields;

	public static BukkitScheduler scheduler;

	public static void init() {
		Server server = Main.pluginRef.getServer();
		try {
			// Field consoleField = server.getClass().getDeclaredField("console");
			// consoleField.setAccessible(true);
			// minecraftServer = consoleField.get(server);
			// recentTps = minecraftServer.getClass().getSuperclass().getDeclaredMethod("getTps");
			recentTps = Bukkit.class.getDeclaredMethod("getTPS");
			recentTps.setAccessible(true);
		} catch (Exception e) {
		}

		globalScoreboard = server.getScoreboardManager().getMainScoreboard();

		scheduler = server.getScheduler();
	}

	public static void setupConfig() {
		FileConfiguration conf = Main.pluginRef.getConfig();

		configFields = Arrays.stream(Config.class.getDeclaredFields()).filter(f -> Modifier.isStatic(f.getModifiers())).toList();

		try {
			for (Field f : configFields) {
				conf.addDefault(f.getName(), f.get(null));
			}

			var translatables = Arrays.stream(i18n.values()).collect(Collectors.toMap(Enum::name, status -> status));

			for (var translatable : translatables.entrySet()) {
				conf.addDefault("translation."+translatable.getKey(), translatable.getValue().get());
			}
	
			conf.options().copyDefaults(true);
	
			Main.pluginRef.saveConfig();
	
			for(Field f : configFields) {
	
				if(ReflectionHelper.isAssignableTo(conf.get(f.getName()).getClass(), f.getType())) {
					f.set(null, conf.get(f.getName())); // load from config if matches type
				} else {
					conf.set(f.getName(), f.get(null)); // invalid type -> set default
				}
	
			}

			for (var translatable : translatables.entrySet()) {
				translatable.getValue().updateTranslation(conf.getString("translation."+translatable.getKey(), translatable.getValue().get()));
			}

		} catch(Exception e) {
			e.printStackTrace();
			Log.error("failed to setup config!");
		}



		Main.pluginRef.saveConfig();
	}

	public static void applyCustomBook(PrepareAnvilEvent e, NamespacedKey enchantmentKey, String enchantmentDisplayName) {
		var anvil = e.getInventory();
		var first = anvil.getItem(0);

		if (e.getResult() == null) {
			var item = first.clone();
			var meta = item.getItemMeta();
	
			var lore = Arrays.asList(Util.fixColor(enchantmentDisplayName));
	
			if(meta.hasLore()) {
				lore = meta.getLore();
				lore.add(0, Util.fixColor(enchantmentDisplayName));
			}
	
			meta.setLore(lore);
			
			Persistent.set(meta, enchantmentKey, true);
	
			item.setItemMeta(meta);
	
			e.getView().setRepairCost(0);
	
			e.setResult(item);
		} else { // fix crafting together 2 items with timber "enchant"

			var resultItem = e.getResult();

			var meta = resultItem.getItemMeta();

			var lore = Arrays.asList(Util.fixColor(enchantmentDisplayName));
	
			if(meta.hasLore()) {
				lore = meta.getLore();
				lore.add(0, Util.fixColor(enchantmentDisplayName));
			}

			meta.setLore(lore);
			Persistent.set(meta, enchantmentKey, true);

			resultItem.setItemMeta(meta);

		}
	}

	public static void saveConfig() {

		FileConfiguration conf = Main.pluginRef.getConfig();

		try {
			for (Field f : configFields) {
				conf.set(f.getName(), f.get(null));
			}
		} catch (Exception e) {
			e.printStackTrace();
			Log.error("failed to save config!");
		}

		Main.pluginRef.saveConfig();
	}

	public static String fixColor(String text) {
		return ChatColor.translateAlternateColorCodes('&', text);
	}

	public static Objective getObjectiveSafe(String name) {
		return getObjectiveSafe(name, name, Criteria.DUMMY);
	}

	public static Objective getObjectiveSafe(String name, String displayName) {
		return getObjectiveSafe(name, displayName, Criteria.DUMMY);
	}

	public static Objective getObjectiveSafe(String name, String displayName, Criteria criteria) {
		return getObjectiveSafe(name, displayName, criteria, null);
	}

	public static Objective getObjectiveSafe(String name, String displayName, Criteria criteria, DisplaySlot slot) {
		if (globalScoreboard.getObjective(name) == null) {
			Objective o = globalScoreboard.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
			if (slot != null)
				o.setDisplaySlot(slot);
			return o;
		} else {
			return globalScoreboard.getObjective(name);
		}
	}

	public static Team getTeamSafe(String name) {
		if(globalScoreboard.getTeam(name) == null) {
			return globalScoreboard.registerNewTeam(name);
		} else {
			return globalScoreboard.getTeam(name);
		}
	}

	public static double getTPSLastMin() {
		try {
			//TODO: fixme
			return ((double[]) recentTps.invoke(null))[0];
		} catch (Exception e) {
			return 0;
		}
	}

	public static void modifyScore(Score score, IntFunction<Integer> handle) {
		score.setScore(handle.apply(score.getScore()));
	}

	public static void setMetadata(Metadatable where, String key, Object what) {
		where.setMetadata(key, new FixedMetadataValue(Main.pluginRef, what));
	}

	public static <T extends Object> T getMetadata(Metadatable from, String key, Class<T> clazz) {
		Optional<MetadataValue> metaVal = from.getMetadata(key).stream().filter(v -> v.getOwningPlugin().equals(Main.pluginRef)).findFirst();
		if (metaVal.isPresent() && clazz.isInstance(metaVal.get().value()))
			return clazz.cast(metaVal.get().value());
		return null;
	}

	static final Pattern __commandParser = Pattern.compile("\"([^\"]*)\"|([^\\s\"]+)");
	public static String[] parseCommandArgs(String[] args) {
        Matcher matcher = __commandParser.matcher(String.join(" ", args));
        
        List<String> result = new ArrayList<>();
        
        while (matcher.find()) {
			result.add(matcher.group(matcher.group(1) != null ? 1 : 2));
        }
        
        return result.toArray(new String[0]);
    }

	public static Location findNearestFreeSpot(Location origin, int radius) {
		World world = origin.getWorld();
		if (world == null || radius < 0) return null;

		int centerX = origin.getBlockX();
		int centerY = origin.getBlockY();
		int centerZ = origin.getBlockZ();
		int radiusSquared = radius * radius;

		Location best = null;
		double bestDistanceSquared = Double.MAX_VALUE;

		for (int x = centerX - radius; x <= centerX + radius; x++) {
			for (int z = centerZ - radius; z <= centerZ + radius; z++) {
				for (int y = centerY - radius; y <= centerY + radius; y++) {
					int dx = x - centerX;
					int dy = y - centerY;
					int dz = z - centerZ;
					int distanceSquared = dx * dx + dy * dy + dz * dz;

					if (distanceSquared > radiusSquared ||
						distanceSquared >= bestDistanceSquared) {
						continue;
					}

					Block floor = world.getBlockAt(x, y - 1, z);
					Block feet = world.getBlockAt(x, y, z);
					Block head = world.getBlockAt(x, y + 1, z);

					if (floor.getType().isSolid()
							&& feet.isPassable()
							&& head.isPassable()
							&& !feet.isLiquid()
							&& !head.isLiquid()) {
						best = new Location(world, x + 0.5, y, z + 0.5);
						bestDistanceSquared = distanceSquared;
					}
				}
			}
		}

		return best; // null if no suitable spot was found
	}

	public static String toColorCode(DyeColor c) {
		switch (c) {
			case BLACK:		return "&" + ChatColor.BLACK.getChar();
			case WHITE:		return "&" + ChatColor.WHITE.getChar();
			case BLUE: 		return "&" + ChatColor.DARK_BLUE.getChar();
			case BROWN:		return "&" + ChatColor.GOLD.getChar();
			case CYAN:		return "&" + ChatColor.AQUA.getChar();
			case GRAY:		return "&" + ChatColor.DARK_GRAY.getChar();
			case GREEN:		return "&" + ChatColor.DARK_GREEN.getChar();
			case LIGHT_BLUE:return "&" + ChatColor.BLUE.getChar();
			case LIGHT_GRAY:return "&" + ChatColor.GRAY.getChar();
			case LIME:		return "&" + ChatColor.GREEN.getChar();
			case MAGENTA:	return "&" + ChatColor.RED.getChar();
			case ORANGE:	return "&" + ChatColor.GOLD.getChar();
			case PINK:		return "&" + ChatColor.LIGHT_PURPLE.getChar();
			case PURPLE:	return "&" + ChatColor.DARK_PURPLE.getChar();
			case RED:		return "&" + ChatColor.DARK_RED.getChar();
			case YELLOW:	return "&" + ChatColor.YELLOW.getChar();
			default: return "";
		}
	}

	private static class ReflectionHelper {
		private static final Map<Class<?>, Class<?>> primitiveWrapperMap = Map.of(
			boolean.class, Boolean.class,
			byte.class, Byte.class,
			char.class, Character.class,
			double.class, Double.class,
			float.class, Float.class,
			int.class, Integer.class,
			long.class, Long.class,
			short.class, Short.class
		);

		private static boolean isPrimitiveWrapperOf(Class<?> targetClass, Class<?> primitive) {
			if (!primitive.isPrimitive()) {
				throw new IllegalArgumentException("First argument has to be primitive type");
			}
			return primitiveWrapperMap.get(primitive) == targetClass;
		}

		public static boolean isAssignableTo(Class<?> from, Class<?> to) {
			if (to.isAssignableFrom(from)) {
				return true;
			}
			if (from.isPrimitive()) {
				return isPrimitiveWrapperOf(to, from);
			}
			if (to.isPrimitive()) {
				return isPrimitiveWrapperOf(from, to);
			}
			return false;
		}
	}

}
