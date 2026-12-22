package dev.cmplx.servertweaks.tweaks;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import dev.cmplx.servertweaks.utils.ItemSerializer;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;

public class PerPlayerLoot implements Listener {

	static final Random rng = new Random();
	static final Gson gson = new Gson();
	static final Type lootMap = new TypeToken<Map<UUID, Object[]>>(){}.getType();

	LootTable getLootTable(BlockState blockstate) {
		if (!((blockstate instanceof Chest) || (blockstate instanceof Barrel))) return null;
		return ((Lootable) blockstate).getLootTable();
	}

	boolean isLootable(Block b) {
		return getLootTable(b.getState()) != null;
	}

	class PerPlayerLootInvHolder implements InventoryHolder {

		Container container;
		Inventory inv;
		NamespacedKey playerKey;

		public PerPlayerLootInvHolder(Player p, Container c, LootTable lootTable) {
			this.container = c;
			this.inv = Bukkit.createInventory(this, container.getSnapshotInventory().getSize());
			this.playerKey = Keys.newKey("per_player_loot/"+p.getUniqueId());

			var contentJson = Persistent.getString(c, playerKey);

			if (contentJson != null) {
				inv.setContents(ItemSerializer.arrayFromJSON(contentJson));
			} else {
				lootTable.fillInventory(inv, rng, new LootContext.Builder(container.getLocation()).build());
				sync();
			}
		}

		void sync() {
			Persistent.set(container, playerKey, ItemSerializer.toJSON(inv.getContents()));
			container.update(true);
		}

		@Override
		public Inventory getInventory() {
			return inv;
		}

	}

	@EventHandler
	void onTryLoot(PlayerInteractEvent e) {
		if (e.getPlayer().getGameMode() == GameMode.SPECTATOR) return;
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

		var blockstate = e.getClickedBlock().getState();
		var lootTable = getLootTable(blockstate);
		if (lootTable == null) return;

		var container = (Container) blockstate;

		e.setCancelled(true);
		e.getPlayer().openInventory(new PerPlayerLootInvHolder(e.getPlayer(), container, lootTable).getInventory());

	}

	@EventHandler
	void onLootContainerClose(InventoryCloseEvent e) {
		if (e.getInventory().getHolder() instanceof PerPlayerLootInvHolder holder)
			holder.sync();
	}

	@EventHandler
	void onTryBreakLootChest(BlockBreakEvent e) {
		if (!isLootable(e.getBlock())) return;
		
		if (!e.getPlayer().isSneaking()) {
			e.getPlayer().sendMessage("nix da loot kiste kaput machen");
			e.setCancelled(true);
		} else {
			e.setDropItems(false);
		}
	}

}