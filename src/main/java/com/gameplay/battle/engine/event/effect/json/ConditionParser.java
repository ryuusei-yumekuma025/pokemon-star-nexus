package com.gameplay.battle.engine.event.effect.json;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//	JSON -> Condition. Ba dạng, mỗi object đúng MỘT dạng:
//	  {"type":"HITS_LANDED","args":[10]}      điều kiện đơn (args không bắt buộc)
//	  {"and":[ ... ]}  {"or":[ ... ]}         ghép, lồng nhau tuỳ ý
//	  {"not": { ... }}                        đảo
//	Viết tắt: "HP_FULL" (chuỗi) = {"type":"HP_FULL"}
public class ConditionParser {

	private final ConditionRegistry registry;

	public ConditionParser(ConditionRegistry registry) {
		this.registry = registry;
	}

	public Condition parse(Object node, String path) {
		if (node instanceof String text) {
			return leaf(text, List.of(), path);
		}
		if (!(node instanceof Map<?, ?> map)) {
			throw new EffectParseException(path, "condition phải là object hoặc chuỗi");
		}
		if (map.containsKey("type")) {
			JsonReaders.requireOnly(map, List.of("type", "args"), path);
			return leaf(JsonReaders.string(map, "type", path), args(map.get("args"), path + ".args"), path + ".type");
		}
		if (map.containsKey("and")) {
			JsonReaders.requireOnly(map, List.of("and"), path);
			return combine(map.get("and"), path + ".and", true);
		}
		if (map.containsKey("or")) {
			JsonReaders.requireOnly(map, List.of("or"), path);
			return combine(map.get("or"), path + ".or", false);
		}
		if (map.containsKey("not")) {
			JsonReaders.requireOnly(map, List.of("not"), path);
			return parse(map.get("not"), path + ".not").negate();
		}
		throw new EffectParseException(path, "condition cần một trong: type, and, or, not (đang có " + map.keySet() + ")");
	}

	private Condition leaf(String kind, List<String> args, String path) {
		try {
			return registry.parse(kind, args);
		} catch (IllegalArgumentException | IllegalStateException e) {
			throw new EffectParseException(path, e.getMessage());
		}
	}

	private Condition combine(Object node, String path, boolean all) {
		if (!(node instanceof List<?> list) || list.isEmpty()) {
			throw new EffectParseException(path, "cần một mảng có ít nhất một điều kiện");
		}
		Condition result = null;
		for (int i = 0; i < list.size(); i++) {
			Condition part = parse(list.get(i), path + "[" + i + "]");
			result = result == null ? part : (all ? result.and(part) : result.or(part));
		}
		return result;
	}

	//	Đọc args: mảng gồm chuỗi / số / true,false -> danh sách chuỗi (số nguyên không có ".0")
	public static List<String> args(Object node, String path) {
		if (node == null) {
			return List.of();
		}
		if (!(node instanceof List<?> list)) {
			throw new EffectParseException(path, "args phải là một mảng");
		}
		List<String> result = new ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			Object item = list.get(i);
			if (item instanceof String || item instanceof Boolean) {
				result.add(String.valueOf(item));
			} else if (item instanceof Number number) {
				double value = number.doubleValue();
				result.add(value == Math.rint(value) && !Double.isInfinite(value) ? String.valueOf(number.longValue()) : String.valueOf(value));
			} else {
				throw new EffectParseException(path + "[" + i + "]", "args chỉ nhận chuỗi, số hoặc true/false");
			}
		}
		return result;
	}
}
