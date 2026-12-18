package dev.cmplx.servertweaks.tweaks;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.SmithingRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;

import dev.cmplx.servertweaks.Config;
import dev.cmplx.servertweaks.tweaks.items.GPSCompass;
import dev.cmplx.servertweaks.utils.Keys;

public class CraftingCustomizer {

	public static void init() {
		/* Cobble -> Gravel */
		NamespacedKey cobble_gravel_key = Keys.newKey("cobble_gravel_recipe");
		SmithingRecipe cobble_gravel = new SmithingTransformRecipe(
				cobble_gravel_key,
				new ItemStack(Material.GRAVEL),
				new RecipeChoice.MaterialChoice(Material.COBBLESTONE),
				new RecipeChoice.MaterialChoice(Material.COBBLESTONE),
				new RecipeChoice.MaterialChoice(Material.COBBLESTONE));

		Bukkit.addRecipe(cobble_gravel);

		/* Gravel -> Sand */
		NamespacedKey gravel_sand_key = Keys.newKey("gravel_sand_recipe");
		SmithingRecipe gravel_sand = new SmithingTransformRecipe(
				gravel_sand_key,
				new ItemStack(Material.SAND),
				new RecipeChoice.MaterialChoice(Material.GRAVEL),
				new RecipeChoice.MaterialChoice(Material.GRAVEL),
				new RecipeChoice.MaterialChoice(Material.GRAVEL));

		Bukkit.addRecipe(gravel_sand);

		if (Config.gpsCompass) {
			NamespacedKey gps_compass_key = Keys.newKey("gps_compass_recipe");
			ShapelessRecipe gps_compass = new ShapelessRecipe(gps_compass_key, GPSCompass.gpsCompass);
			gps_compass.addIngredient(Material.COMPASS);
			gps_compass.addIngredient(Material.EMERALD);
			gps_compass.addIngredient(Material.REPEATER);
	
			Bukkit.addRecipe(gps_compass);
		}

	}

}
