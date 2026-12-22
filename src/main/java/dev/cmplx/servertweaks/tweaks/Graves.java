package dev.cmplx.servertweaks.tweaks;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import dev.cmplx.servertweaks.i18n;
import dev.cmplx.servertweaks.utils.ItemSerializer;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;
import dev.cmplx.servertweaks.utils.Skulls;
import dev.cmplx.servertweaks.utils.Util;

public class Graves implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST)
	void onDeath(PlayerDeathEvent e) {
		if (e.getDrops().size() == 0) return;

		var p = e.getEntity();
		var dropsJson = ItemSerializer.toJSON(e.getDrops());

		e.getDrops().clear();

		var nextBest = Util.findNearestFreeSpot(p.getLocation(), 10);
		
		if (nextBest == null) {
			nextBest = e.getEntity().getLocation();
			var below = nextBest.getWorld().getBlockAt(nextBest.clone().add(0, -1, 0));
			if (below.isLiquid() || below.isEmpty()) {
				below.setType(Material.DIRT, true);
			}
		}

		var skull = Skulls.placeTexturedHead(nextBest, Skulls.getTextureID(Skulls.CHEST));

		var location = skull.getBlock().getLocation();
		location.getWorld().spawn(location.add(0.5, 0.5, 0.5), ArmorStand.class, armorStand -> {
			armorStand.setInvisible(true);
			armorStand.setGravity(false);
			armorStand.addScoreboardTag("servertweaks_entity");
			armorStand.setMarker(true);
			armorStand.setCustomNameVisible(true);
			armorStand.setCustomName(i18n.GRAVESTONE.fmt(i18n.param("player", e.getEntity().getName())));
		});

		Persistent.set(skull, Keys.GRAVE, dropsJson);
		skull.update(true, false);
	}

	void cleanupArmorStand(Location l) {
		l.getWorld()
		.getNearbyEntities(l, 1, 1, 1, e -> ((e instanceof ArmorStand as) && as.getScoreboardTags().contains("servertweaks_entity")))
		.stream()
		.forEach(e -> e.remove());
	}

	@EventHandler
	void onOpenGrave(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (!(e.getClickedBlock().getState() instanceof org.bukkit.block.Skull skull)) return;

		var graveContentJson = Persistent.getString(skull, Keys.GRAVE);

		if (graveContentJson == null) return;

		var graveContent = ItemSerializer.arrayFromJSON(graveContentJson);

		var p = e.getPlayer();
		var overflow = p.getInventory().addItem(graveContent).values();
		
		if (overflow.size() > 0) {
			var loc = skull.getBlock().getLocation();
			for(var i : overflow) {
				loc.getWorld().dropItemNaturally(loc, i);
			}
		}
		
		p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
		skull.getBlock().setType(Material.AIR);
		cleanupArmorStand(skull.getBlock().getLocation());
	}

	@EventHandler
	void onBreakGrave(BlockBreakEvent e) {
		if (!(e.getBlock().getState() instanceof org.bukkit.block.Skull skull)) return;
		
		e.setDropItems(false);

		var graveContentJson = Persistent.getString(skull, Keys.GRAVE);
		if (graveContentJson == null) return;
		var graveContent = ItemSerializer.arrayFromJSON(graveContentJson);
		var loc = skull.getBlock().getLocation();
		for(var i : graveContent) {
			loc.getWorld().dropItemNaturally(loc, i);
		}

		cleanupArmorStand(e.getBlock().getLocation());
	}

}
