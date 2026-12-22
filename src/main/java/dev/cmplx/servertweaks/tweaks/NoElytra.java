package dev.cmplx.servertweaks.tweaks;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.AsyncStructureGenerateEvent;
import org.bukkit.generator.structure.Structure;

import dev.cmplx.servertweaks.tweaks.items.GrapplingHook;
import dev.cmplx.servertweaks.utils.Keys;

public class NoElytra implements Listener {
	
	@EventHandler
	void onEndCityGenerate(AsyncStructureGenerateEvent e) {
		if (e.getStructure() != Structure.END_CITY) return;

		e.setEntityTransformer(Keys.newKey("end_city_gen_hook"), (region, x, y, z, entity, allowedToSpawn) -> {
			if (entity instanceof ItemFrame iframe) {
				iframe.setItem(GrapplingHook.grapplingHook.clone());
			}
			return true;
		});

	}

}
