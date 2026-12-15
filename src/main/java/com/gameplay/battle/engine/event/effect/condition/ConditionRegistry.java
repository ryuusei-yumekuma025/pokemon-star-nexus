package com.gameplay.battle.engine.event.effect.condition;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

//	Tra điều kiện theo tên (đọc từ dữ liệu): mỗi loại đăng ký một lần, thêm loại mới không phải sửa chỗ khác
public class ConditionRegistry {

	private final Map<String, Function<List<String>, Condition>> factories = new HashMap<>();

	public ConditionRegistry register(String kind, Function<List<String>, Condition> factory) {
		String key = normalize(kind);
		if (factories.containsKey(key)) {
			throw new IllegalArgumentException("Điều kiện đã đăng ký: " + key);
		}
		factories.put(key, factory);
		return this;
	}

	//	args: tham số đã tách sẵn (vd. "hits_landed:10" -> kind "hits_landed", args ["10"])
	public Condition parse(String kind, List<String> args) {
		Function<List<String>, Condition> factory = factories.get(normalize(kind));
		if (factory == null) {
			throw new IllegalArgumentException("Điều kiện không tồn tại: " + kind);
		}
		return factory.apply(args);
	}

	public boolean has(String kind) {
		return factories.containsKey(normalize(kind));
	}

	private static String normalize(String kind) {
		return kind.trim().toUpperCase(Locale.ROOT);
	}
}
