package dev.cmplx.servertweaks.utils;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.bukkit.inventory.ItemStack;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;


public class ItemSerializer {
	
	static final Gson gson = new Gson();
	static final Type itemStackArray = new TypeToken<Map<String,Object>[]>(){}.getType();

	public static String toJSON(List<ItemStack> list) {
		return toJSON(list.toArray(ItemStack[]::new));
	}

	public static String toJSON(ItemStack[] array) {
		return gson.toJson(Arrays.stream(array).map(i -> i != null ? i.serialize() : null).toArray());
	}

	public static ItemStack[] arrayFromJSON(String json) {
		Map<String,Object>[] serializedItems = gson.fromJson(json, itemStackArray);
		return Arrays.stream(serializedItems).map(i -> i != null ? ItemStack.deserialize(i) : null).toArray(ItemStack[]::new);
	}

	public static List<ItemStack> listFromJSON(String json) {
		return Arrays.asList(arrayFromJSON(json));
	}

}
