package dev.cmplx.servertweaks.tweaks.items;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import dev.cmplx.servertweaks.Main;
import dev.cmplx.servertweaks.commands.DebugItemsCommand;
import dev.cmplx.servertweaks.utils.ItemStackBuilder;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;
import dev.cmplx.servertweaks.utils.Util;

public class GrapplingHook implements Listener {

	public static final ItemStack grapplingHook = new ItemStackBuilder(Material.FISHING_ROD).setName("&5Grappling Hook").setPersistent(Keys.GRAPPLING_HOOK, true).build();

	static { DebugItemsCommand.DebugItems.add(grapplingHook); }

    @EventHandler
    void onFish(PlayerFishEvent e) {
        Player p = e.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();

        if (item.getType() != Material.FISHING_ROD) return;
		if (!Persistent.getBool(item.getItemMeta(), Keys.GRAPPLING_HOOK)) return;

		if (e.getState() == PlayerFishEvent.State.FISHING) {
			e.getHook().setVelocity(e.getHook().getVelocity().multiply(2));
		}

		Persistent.set(e.getHook(), Keys.GRAPPLING_HOOK, true);
		Util.setMetadata(e.getHook(), "launcher", e.getPlayer());
    }

    @EventHandler
	void onGrappleLand(ProjectileHitEvent e) {
		if (e.getHitBlock() == null) return;
		if (!(e.getEntity() instanceof FishHook h)) return;
		if (!Persistent.getBool(h, Keys.GRAPPLING_HOOK)) return;
		var p = Util.getMetadata(h, "launcher", Player.class);
		if (p != null) {
			h.remove();
			pullPlayer(p, e.getEntity().getLocation());
			p.playSound(p.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1, 1);
		}
	}

	void pullPlayer(Player player, Location target) {
        new BukkitRunnable() {
			long tickCount = 0;
            @Override
            public void run() {

                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }

				if (this.tickCount > 80) {
					cancel();
					return;
				}

                Vector direction = target.toVector().subtract(player.getLocation().toVector());

                double distance = direction.length();

                if (distance < 2.0) {
                    cancel();
                    return;
                }

                direction.normalize().multiply(1.2);

                player.setVelocity(direction);
				tickCount++;
            }
        }.runTaskTimer(Main.pluginRef, 0L, 1L);
    }

}
