package dev.cmplx.servertweaks.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class Persistent {
	
	static final Gson gson = new Gson();
	static final Type stringList = new TypeToken<List<String>>(){}.getType();

	public static void set(PersistentDataHolder holder, NamespacedKey key, String value) {
		holder.getPersistentDataContainer().set(key, PersistentDataType.STRING, value);
	}

	public static void set(PersistentDataHolder holder, NamespacedKey key, List<String> value) {
		holder.getPersistentDataContainer().set(key, PersistentDataType.STRING, gson.toJson(value.toArray()));
	}

	public static void set(PersistentDataHolder holder, NamespacedKey key, int value) {
		holder.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, value);
	}

	public static void set(PersistentDataHolder holder, NamespacedKey key, boolean value) {
		holder.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, value);
	}

	public static void setSerialized(PersistentDataHolder holder, NamespacedKey key, Serializable value) throws IOException{
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		new ObjectOutputStream(bytes).writeObject(value);
		holder.getPersistentDataContainer().set(key, PersistentDataType.BYTE_ARRAY, bytes.toByteArray());
	}

	public static <T extends Serializable> T getSerializable(PersistentDataHolder holder, NamespacedKey key, Class<T> clazz) {
		byte[] bytes = holder.getPersistentDataContainer().get(key, PersistentDataType.BYTE_ARRAY);
		if(bytes == null) return null;
		try {
			Object obj = new ObjectInputStream(new ByteArrayInputStream(bytes)).readObject();
			if (clazz.isInstance(obj))
				return clazz.cast(obj);
		} catch (Exception ex) {}

		return null;
	}

	public static Integer getInt(PersistentDataHolder holder, NamespacedKey key) {
		return holder.getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
	}

	public static String getString(PersistentDataHolder holder, NamespacedKey key) {
		return holder.getPersistentDataContainer().get(key, PersistentDataType.STRING);
	}

	public static boolean getBool(PersistentDataHolder holder, NamespacedKey key) {
		return holder.getPersistentDataContainer().getOrDefault(key, PersistentDataType.BOOLEAN, false);
	}

	public static List<String> getStringList(PersistentDataHolder holder, NamespacedKey key) {
		var list = holder.getPersistentDataContainer().get(key, PersistentDataType.STRING);
		if (list == null) return null;
		return Arrays.asList(gson.fromJson(list, String[].class));
	}


	public static void remove(PersistentDataHolder holder, NamespacedKey key) {
		holder.getPersistentDataContainer().remove(key);
	}

}
