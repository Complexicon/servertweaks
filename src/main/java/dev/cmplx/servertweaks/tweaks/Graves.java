package dev.cmplx.servertweaks.tweaks;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;
import dev.cmplx.servertweaks.utils.Skulls;
import dev.cmplx.servertweaks.utils.Util;

public class Graves implements Listener {

	static final NamespacedKey grave = Keys.newKey("grave");
	static final Gson gson = new Gson();
	static final Type itemStackArray = new TypeToken<Map<String,Object>[]>(){}.getType();

	@EventHandler(priority = EventPriority.HIGHEST)
	void onDeath(PlayerDeathEvent e) {
		var drops = new ArrayList<ItemStack>();

		for (var i : e.getDrops()) {
			drops.add(i);
		}

		var p = e.getEntity();

		if (drops.size() == 0) return;

		e.getDrops().clear();
		var nextBest = Util.findNearestFreeSpot(p.getLocation(), 10);
		
		if (nextBest == null) {
			nextBest = e.getEntity().getLocation();
			var below = nextBest.getWorld().getBlockAt(nextBest.clone().add(0, -1, 0));
			if (below.isLiquid() || below.isEmpty()) {
				below.setType(Material.DIRT, true);
			}
		}

		var skull = Skulls.placeTexturedHead(nextBest, "d5c6dc2bbf51c36cfc7714585a6a5683ef2b14d47d8ff714654a893f5da622");
		var dropsJson = gson.toJson(drops.stream().map(i -> i.serialize()).toArray());
		Persistent.set(skull, grave, dropsJson);
		skull.update(true, false);
	}

	@EventHandler
	void onOpenGrave(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (!(e.getClickedBlock().getState() instanceof org.bukkit.block.Skull skull)) return;

		var contents = Persistent.getString(skull, grave);

		if (contents == null) return;

		Map<String,Object>[] serializedItems = gson.fromJson(contents, itemStackArray);

		var items = Arrays.asList(serializedItems).stream().map(i -> ItemStack.deserialize(i)).toArray(ItemStack[]::new);

		var p = e.getPlayer();
		var overflow = p.getInventory().addItem(items).values();
		
		if (overflow.size() > 0) {
			var loc = skull.getBlock().getLocation();
			for(var i : overflow) {
				loc.getWorld().dropItemNaturally(loc, i);
			}
		}
		
		p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
		skull.getBlock().setType(Material.AIR);
	}

}
