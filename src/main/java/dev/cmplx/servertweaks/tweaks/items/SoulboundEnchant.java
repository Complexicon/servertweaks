package dev.cmplx.servertweaks.tweaks.items;

import java.util.ArrayList;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerRespawnEvent.RespawnReason;
import org.bukkit.inventory.ItemStack;

import dev.cmplx.servertweaks.commands.DebugItemsCommand;
import dev.cmplx.servertweaks.utils.ItemStackBuilder;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;
import dev.cmplx.servertweaks.utils.Util;

public class SoulboundEnchant implements Listener {

	public static final ItemStack book = 
		new ItemStackBuilder(Material.ENCHANTED_BOOK)
		.setLore("&5Seelengebunden")
		.setPersistent(Keys.SOULBOUND, true)
		.build();

	static { DebugItemsCommand.DebugItems.add(book); }

	@EventHandler
	public void onAnvilCraft(PrepareAnvilEvent e) {
		var anvil = e.getInventory();
		var first = anvil.getItem(0);
		var second = anvil.getItem(1);

		if (first == null || second == null)
			return;

		if(first.getAmount() != 1)
			return;

		if(!Persistent.getBool(second.getItemMeta(), Keys.SOULBOUND))
			return;

		Util.applyCustomBook(e, Keys.SOULBOUND, "&5Seelengebunden");
	}

	@EventHandler
	public void onPlayerDeath(PlayerDeathEvent e) {
		var soulboundItems = new ArrayList<ItemStack>();
		var unboundItems = new ArrayList<ItemStack>();
		for (var i : e.getDrops()) {
			if (Persistent.getBool(i.getItemMeta(), Keys.SOULBOUND)) {
				soulboundItems.add(i);
			} else {
				unboundItems.add(i);
			}
		}

		e.getDrops().clear();
		e.getDrops().addAll(unboundItems);

		// possible bug:
		// when player dies and server crashes at the same time, soulbound items are gone
		// FixedMetadataValue is not persistent
		Util.setMetadata(e.getEntity(), "soulboundItems", soulboundItems);
	}

	@EventHandler
	public void onPlayerRespawn(PlayerRespawnEvent e) {
		if (e.getRespawnReason() != RespawnReason.DEATH) return; // prevent duping of soulbound items when going through end portal

		@SuppressWarnings("unchecked")
		var items = (ArrayList<ItemStack>) Util.getMetadata(e.getPlayer(), "soulboundItems", new ArrayList<ItemStack>().getClass());
		if (items == null) return;
		e.getPlayer().getInventory().addItem(items.toArray(new ItemStack[]{}));
	}

}
