package com.gameplay.battle.engine.event.effect.json;

import java.util.List;
import java.util.Locale;
import java.util.Map;

//	Các hàm đọc trường có kiểm tra và báo lỗi kèm path. Dùng chung cho ConditionParser và EffectParser
public final class JsonReaders {

	private JsonReaders() {
	}

	//	Báo lỗi khoá lạ: gõ sai tên khoá (vd. "colldown") phải bị bắt, không được lặng lẽ bỏ qua
	public static void requireOnly(Map<?, ?> map, List<String> allowed, String path) {
		for (Object key : map.keySet()) {
			if (!allowed.contains(String.valueOf(key))) {
				throw new EffectParseException(path + "." + key, "khoá không hợp lệ (chỉ có: " + allowed + ")");
			}
		}
	}

	public static String string(Map<?, ?> map, String key, String path) {
		Object value = map.get(key);
		if (!(value instanceof String text) || text.isBlank()) {
			throw new EffectParseException(path + "." + key, "bắt buộc, là một chuỗi");
		}
		return text.trim();
	}

	public static int positiveInt(Map<?, ?> map, String key, String path, boolean allowZero) {
		Object value = map.get(key);
		if (!(value instanceof Number number) || number.doubleValue() != Math.rint(number.doubleValue())
				|| Math.abs(number.doubleValue()) > Integer.MAX_VALUE) {
			throw new EffectParseException(path + "." + key, "bắt buộc, là số nguyên");
		}
		int result = number.intValue();
		if (result < (allowZero ? 0 : 1)) {
			throw new EffectParseException(path + "." + key, "phải >= " + (allowZero ? 0 : 1));
		}
		return result;
	}

	public static <E extends Enum<E>> E enumValue(Class<E> type, String text, String path) {
		try {
			return Enum.valueOf(type, text.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new EffectParseException(path, "\"" + text + "\" không hợp lệ, chọn một trong: " + List.of(type.getEnumConstants()));
		}
	}
}
