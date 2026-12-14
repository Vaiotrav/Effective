package org.ladysnake.effective.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Minimal in-tree stand-in for MidnightLib's {@code MidnightConfig}, which is not available for Minecraft 26.4 here.
 * <p>
 * It keeps the same annotations and the same file ({@code config/<modid>.json}, one JSON key per {@link Entry} field),
 * so existing Effective config files keep working. It has no in-game config screen: edit the JSON file instead.
 */
public abstract class MiniConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("effective-config");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Entry {
		String category() default "default";

		double min() default Double.NEGATIVE_INFINITY;

		double max() default Double.POSITIVE_INFINITY;

		boolean isSlider() default false;
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Comment {
		String category() default "default";

		boolean centered() default false;
	}

	public static void init(String modid, Class<?> config) {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(modid + ".json");

		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				JsonElement parsed = JsonParser.parseReader(reader);
				if (parsed != null && parsed.isJsonObject()) {
					JsonObject json = parsed.getAsJsonObject();
					for (Field field : entries(config)) {
						JsonElement value = json.get(field.getName());
						if (value == null || value.isJsonNull()) {
							continue;
						}
						try {
							Object read = GSON.fromJson(value, field.getGenericType());
							if (read != null) {
								field.set(null, clamp(field, read));
							}
						} catch (Exception e) {
							LOGGER.warn("Ignoring invalid value for '{}' in {}: {}", field.getName(), path, e.toString());
						}
					}
				}
			} catch (Exception e) {
				LOGGER.warn("Could not read {}, using defaults", path, e);
			}
		}

		write(path, config);
	}

	private static Object clamp(Field field, Object value) {
		Entry entry = field.getAnnotation(Entry.class);
		if (value instanceof Number number && entry != null) {
			double d = Math.max(entry.min(), Math.min(entry.max(), number.doubleValue()));
			Class<?> type = field.getType();
			if (type == int.class || type == Integer.class) return (int) Math.round(d);
			if (type == float.class || type == Float.class) return (float) d;
			if (type == double.class || type == Double.class) return d;
			if (type == long.class || type == Long.class) return Math.round(d);
		}
		return value;
	}

	private static void write(Path path, Class<?> config) {
		JsonObject json = new JsonObject();
		for (Field field : entries(config)) {
			try {
				json.add(field.getName(), GSON.toJsonTree(field.get(null), field.getGenericType()));
			} catch (IllegalAccessException e) {
				LOGGER.warn("Could not save config entry '{}'", field.getName(), e);
			}
		}
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(json, writer);
			}
		} catch (Exception e) {
			LOGGER.warn("Could not write {}", path, e);
		}
	}

	private static java.util.List<Field> entries(Class<?> config) {
		java.util.List<Field> fields = new java.util.ArrayList<>();
		for (Field field : config.getFields()) {
			if (Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()) && field.isAnnotationPresent(Entry.class)) {
				fields.add(field);
			}
		}
		return fields;
	}
}
