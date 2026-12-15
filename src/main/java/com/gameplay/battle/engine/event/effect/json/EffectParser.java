package com.gameplay.battle.engine.event.effect.json;

import com.gameplay.battle.engine.event.BattleEvent;
import com.gameplay.battle.engine.event.EventScope;
import com.gameplay.battle.engine.event.effect.CooldownSpec;
import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.Lifetime;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionRegistry;
import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.counter.CooldownUnit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//	JSON -> Effect. Một effect:
//	{
//	  "id": "FULL_HP_GUARD",                      bắt buộc, duy nhất
//	  "event": "BEFORE_DAMAGED",                  bắt buộc, tên trong BattleEvent
//	  "scope": "SELF",                            SELF (mặc định) | ALLY | OPPONENT | ANY
//	  "condition": { ... },                       không có = luôn đúng (xem ConditionParser)
//	  "cooldown": {"unit":"TURNS","amount":3},    không có = không hồi; unit: TURNS | HITS | ROUNDS
//	  "lifetime": "BATTLE" hoặc {"type":"TURNS","amount":3} hoặc {"type":"USES","amount":1}   mặc định BATTLE
//	  "actions": [ {"type":"REDUCE_DAMAGE","args":[0.3]}, ... ]    bắt buộc, ít nhất một
//	}
//	Gốc file: một effect, một mảng effect, hoặc {"effects":[ ... ]}
public class EffectParser {

	private static final List<String> EFFECT_KEYS = List.of("id", "event", "scope", "condition", "cooldown", "lifetime", "actions");

	private final ConditionParser conditions;
	private final ActionRegistry actions;

	public EffectParser(ConditionParser conditions, ActionRegistry actions) {
		this.conditions = conditions;
		this.actions = actions;
	}

	//	Đọc cả file/chuỗi JSON, trả mọi effect trong đó. Lỗi cú pháp: JsonSyntaxException; lỗi nội dung: EffectParseException
	public List<Effect> parseAll(String json) {
		return parseAll(Json.parse(json));
	}

	//	Nhận cây dữ liệu đã đọc sẵn (Map / List / ...) từ bất kỳ thư viện JSON nào, vd. Jackson
	public List<Effect> parseAll(Object root) {
		List<Effect> result = new ArrayList<>();
		if (root instanceof List<?> list) {
			for (int i = 0; i < list.size(); i++) {
				result.add(parseEffect(list.get(i), "effects[" + i + "]"));
			}
		} else if (root instanceof Map<?, ?> map && map.containsKey("effects")) {
			JsonReaders.requireOnly(map, List.of("effects"), "$");
			if (!(map.get("effects") instanceof List<?> list)) {
				throw new EffectParseException("effects", "phải là một mảng");
			}
			for (int i = 0; i < list.size(); i++) {
				result.add(parseEffect(list.get(i), "effects[" + i + "]"));
			}
		} else {
			result.add(parseEffect(root, "effect"));
		}
		return result;
	}

	public Effect parseEffect(Object node, String path) {
		if (!(node instanceof Map<?, ?> map)) {
			throw new EffectParseException(path, "effect phải là một object");
		}
		JsonReaders.requireOnly(map, EFFECT_KEYS, path);
		String id = JsonReaders.string(map, "id", path);
		BattleEvent event = JsonReaders.enumValue(BattleEvent.class, JsonReaders.string(map, "event", path), path + ".event");
		EventScope scope = map.containsKey("scope")
				? JsonReaders.enumValue(EventScope.class, JsonReaders.string(map, "scope", path), path + ".scope")
				: EventScope.SELF;
		Condition condition = map.containsKey("condition")
				? conditions.parse(map.get("condition"), path + ".condition")
				: Condition.always();
		CooldownSpec cooldown = parseCooldown(map.get("cooldown"), path + ".cooldown");
		Lifetime lifetime = parseLifetime(map.get("lifetime"), path + ".lifetime");
		List<Action> actionList = parseActions(map.get("actions"), path + ".actions");
		try {
			return new Effect(id, event, scope, condition, cooldown, lifetime, actionList);
		} catch (IllegalArgumentException e) {
			throw new EffectParseException(path, e.getMessage());
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Các phần con																									*/

	private CooldownSpec parseCooldown(Object node, String path) {
		if (node == null) {
			return CooldownSpec.NONE;
		}
		if (!(node instanceof Map<?, ?> map)) {
			throw new EffectParseException(path, "cooldown phải là object {\"unit\":..., \"amount\":...}");
		}
		JsonReaders.requireOnly(map, List.of("unit", "amount"), path);
		CooldownUnit unit = JsonReaders.enumValue(CooldownUnit.class, JsonReaders.string(map, "unit", path), path + ".unit");
		return new CooldownSpec(unit, JsonReaders.positiveInt(map, "amount", path, true));
	}

	private Lifetime parseLifetime(Object node, String path) {
		if (node == null) {
			return Lifetime.BATTLE;
		}
		if (node instanceof String text) {
			Lifetime.Type type = JsonReaders.enumValue(Lifetime.Type.class, text, path);
			if (type != Lifetime.Type.BATTLE) {
				throw new EffectParseException(path, type + " cần amount: {\"type\":\"" + type + "\",\"amount\":n}");
			}
			return Lifetime.BATTLE;
		}
		if (!(node instanceof Map<?, ?> map)) {
			throw new EffectParseException(path, "lifetime phải là chuỗi hoặc object");
		}
		JsonReaders.requireOnly(map, List.of("type", "amount"), path);
		Lifetime.Type type = JsonReaders.enumValue(Lifetime.Type.class, JsonReaders.string(map, "type", path), path + ".type");
		int amount = type == Lifetime.Type.BATTLE ? 0 : JsonReaders.positiveInt(map, "amount", path, false);
		return new Lifetime(type, amount);
	}

	private List<Action> parseActions(Object node, String path) {
		if (!(node instanceof List<?> list) || list.isEmpty()) {
			throw new EffectParseException(path, "bắt buộc, là một mảng có ít nhất một action");
		}
		List<Action> result = new ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			String itemPath = path + "[" + i + "]";
			if (!(list.get(i) instanceof Map<?, ?> map)) {
				throw new EffectParseException(itemPath, "action phải là object {\"type\":..., \"args\":[...]}");
			}
			JsonReaders.requireOnly(map, List.of("type", "args"), itemPath);
			String kind = JsonReaders.string(map, "type", itemPath);
			List<String> args = ConditionParser.args(map.get("args"), itemPath + ".args");
			try {
				result.add(actions.parse(kind, args));
			} catch (IllegalArgumentException | IllegalStateException e) {
				throw new EffectParseException(itemPath, e.getMessage());
			}
		}
		return result;
	}
}
