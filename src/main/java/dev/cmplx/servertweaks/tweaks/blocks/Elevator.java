package dev.cmplx.servertweaks.tweaks.blocks;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.SculkCatalyst;
import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.inventory.ItemStack;

import dev.cmplx.servertweaks.Main;
import dev.cmplx.servertweaks.commands.DebugItemsCommand;
import dev.cmplx.servertweaks.utils.ItemStackBuilder;
import dev.cmplx.servertweaks.utils.Persistent;

public class Elevator implements Listener {
	public static NamespacedKey elevator = new NamespacedKey(Main.pluginRef, "elevator");
	public static ItemStack elevatorBlock = new ItemStackBuilder(Material.BEEHIVE).setName("&5Elevator").setPersistent(elevator, true).build();

	static { DebugItemsCommand.DebugItems.add(elevatorBlock); }

	boolean isElevator(ItemStack is) {
		if (!is.hasItemMeta()) return false;
		return Persistent.getBool(is.getItemMeta(), elevator);
	}

	@EventHandler
	void onElevatorPlace(BlockPlaceEvent e) {
		if (!isElevator(e.getItemInHand())) return;
		var ts = (TileState) e.getBlockPlaced().getState();
		Persistent.set(ts, elevator, true);
		ts.update(true);
	}

	@EventHandler
	void onElevatorBreak(BlockDropItemEvent e) {
		if (!(e.getBlockState() instanceof SculkCatalyst sc)) return;
		if (!Persistent.getBool(sc, elevator)) return;

		var item = e.getItems().stream().filter(v -> v.getItemStack().getType() == Material.BEEHIVE).findFirst();
		if (!item.isPresent()) return;

		var itemstack = item.get().getItemStack();
		var meta = itemstack.getItemMeta();
		meta.setDisplayName(elevatorBlock.getItemMeta().getDisplayName());
		Persistent.set(meta, elevator, true);
		itemstack.setItemMeta(meta);
	}

	Block findNextElevator(boolean up, Location from) {
		for(var i = 1; i < 64; i++) {
			var b = from.getWorld().getBlockAt(from.clone().add(0, up ? i : -i, 0));
			if (!(b.getState() instanceof TileState ts)) continue;
			if (!Persistent.getBool(ts, elevator)) continue;

			return b;
		}

		return null;
	}

	@EventHandler
	void onElevatorMove(PlayerInputEvent e) {
		if (!(e.getInput().isJump() || e.getInput().isSneak())) return;

		var p = e.getPlayer();
		var b = p.getLocation().add(0, -1, 0).getBlock();

		if (!(b.getState() instanceof TileState ts)) return;
		if (!Persistent.getBool(ts, elevator)) return;

		var target = findNextElevator(e.getInput().isJump(), b.getLocation());

		if (target == null) return;

		var loc = p.getLocation();

		loc.setY(target.getY() + 1);

		p.teleport(loc);
		p.playSound(p.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1, 1);
	}

}
