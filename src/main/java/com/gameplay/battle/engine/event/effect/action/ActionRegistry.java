package com.gameplay.battle.engine.event.effect.action;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

//	Tên action -> cách dựng. Giống ConditionRegistry: JSON chỉ ghi tên + args, registry dựng ra Action.
//	Thêm action mới của game: registry.register("TÊN", args -> new MyAction(...))
public class ActionRegistry {

	private final Map<String, Function<List<String>, Action>> factories = new HashMap<>();

	public void register(String kind, Function<List<String>, Action> factory) {
		String key = normalize(kind);
		if (factories.containsKey(key)) {
			throw new IllegalStateException("Action đã đăng ký: " + key);
		}
		factories.put(key, factory);
	}

	public boolean has(String kind) {
		return factories.containsKey(normalize(kind));
	}

	public Action parse(String kind, List<String> args) {
		Function<List<String>, Action> factory = factories.get(normalize(kind));
		if (factory == null) {
			throw new IllegalArgumentException("Không có action \"" + kind + "\". Đã đăng ký: " + factories.keySet());
		}
		return factory.apply(args == null ? List.of() : args);
	}

	private static String normalize(String kind) {
		return kind == null ? "" : kind.trim().toUpperCase(java.util.Locale.ROOT);
	}
}
