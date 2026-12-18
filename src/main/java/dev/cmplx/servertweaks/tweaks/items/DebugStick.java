package dev.cmplx.servertweaks.tweaks.items;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import dev.cmplx.servertweaks.Log;
import dev.cmplx.servertweaks.commands.DebugItemsCommand;
import dev.cmplx.servertweaks.utils.ItemStackBuilder;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;

public class DebugStick implements Listener {
	public static ItemStack debugStick = new ItemStackBuilder(Material.STICK).setName("&aDebugStick").setPersistent(Keys.DEBUG_STICK, true).build();

	static { DebugItemsCommand.DebugItems.add(debugStick); }

	boolean isDebugStick(ItemStack i) {
		if (i == null || !i.hasItemMeta()) return false;
		return Persistent.getBool(i.getItemMeta(), Keys.DEBUG_STICK);
	}

	@EventHandler
	void debugBlock(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (!isDebugStick(e.getItem())) return;

		var block = e.getClickedBlock();

		Log.debug(block);

		// var location = block.getLocation();

		// ArmorStand stand = location.getWorld().spawn(location, ArmorStand.class, armorStand -> {
		// 	// armorStand.setInvisible(true);
		// 	armorStand.setGravity(false); // optional
		// 	armorStand.addScoreboardTag("servertweaks_entity");
		// 	armorStand.setMarker(true);   // optional: tiny hitbox
		// });

		e.setCancelled(true);
	}

	@EventHandler
	void debugEntity(PlayerInteractAtEntityEvent e) {
		if (!isDebugStick(e.getPlayer().getInventory().getItemInMainHand())) return;

		Log.debug(e.getRightClicked());

		e.setCancelled(true);
	}

}
