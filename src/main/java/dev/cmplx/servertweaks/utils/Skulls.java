package dev.cmplx.servertweaks.utils;

import java.net.URI;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Skull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class Skulls {
	
	public static final ItemStack
		NUM0 = createHead("6b87b44111a9f339ed7015d0f2cb646ce6b8c59a0b750b272449aeac25625dfa", "0"),
		NUM1 = createHead("d2d4a69937e0beadc38426c0994b50d950406fd8da9f31c582d46f3b9bfc4c5b", "1"),
		NUM2 = createHead("30a6c7a0d658bb90e27b5934f62a5e15cc9c11c87ae1464a4e79ea66523ba361", "2"),
		NUM3 = createHead("161b31a87b78262c63e94714e5624a2ab5950f75dee32cc3026a5fa7823468de", "3"),
		NUM4 = createHead("3adfd3c99967d3274902ecb6e98658acfdb3918717b2e9037f61c3b4e09e2a1", "4"),
		NUM5 = createHead("8bbaf01909221b9abe945afe7dfdb72f3173311e5620194dd27011a6d554ffc8", "5"),
		NUM6 = createHead("e6ae0fe2256ae356a25f130ae71cf44315157c5fae91d62a4ffb585b16486373", "6"),
		NUM7 = createHead("8f09efe731e73c80b1aee100bb330ab414595ee54a4e2dec439bed3e3649ac96", "7"),
		NUM8 = createHead("d727d4e48f231ce4d871992560f51bf6a3f157c2ffd6f92b860cbb53128426a2", "8"),
		NUM9 = createHead("a473ea351f41e9957f914e3b90f74e9867838b3339d42513ca25ed0f45bc60cb", "9"),
		CHEST = createHead("d5c6dc2bbf51c36cfc7714585a6a5683ef2b14d47d8ff714654a893f5da622", "Chest"),
		ARROW_RIGHT = createHead("aee0f82fb33f6cfa5169b9f5eafe4dc1c73618c9783b131adada411d8f605505", "Forward"),
		ARROW_LEFT = createHead("e35e42fc7060c223acc965f7c5996f272644af40a4723a372f5903f8e9f188e7", "Back")
	;

	public final static ItemStack[] numbers = new ItemStack[]{NUM0,NUM1,NUM2,NUM3,NUM4,NUM5,NUM6,NUM7,NUM8,NUM9};

	public static ItemStack createHead(String id, String name) {
		var skull = new ItemStack(Material.PLAYER_HEAD);
		var skullMeta = (SkullMeta) skull.getItemMeta();
		Persistent.set(skullMeta, Keys.SKULL_TEXTURE_ID, id);
		var profile = Bukkit.getServer().createPlayerProfile(UUID.randomUUID());
		try {
			profile.getTextures().setSkin(URI.create("https://textures.minecraft.net/texture/" + id).toURL());
		} catch (Exception e) {}
		skullMeta.setOwnerProfile(profile);
		skullMeta.setDisplayName(name);
		skull.setItemMeta(skullMeta);

		return skull;
	}

	public static String getTextureID(ItemStack skull) {
		return Persistent.getString(skull.getItemMeta(), Keys.SKULL_TEXTURE_ID);
	}

	public static Skull placeTexturedHead(Location location, String id) {
		var block = location.getBlock();
		block.setType(Material.PLAYER_HEAD);

		var skull = (Skull) block.getState();
		var profile = Bukkit.createPlayerProfile(UUID.randomUUID());
		try {
			profile.getTextures().setSkin(URI.create("http://textures.minecraft.net/texture/"+id).toURL());
		} catch (Exception e) {}

		skull.setOwnerProfile(profile);
		skull.update(true, false);
		
		return skull;
	}

}
