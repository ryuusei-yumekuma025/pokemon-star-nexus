package com.gameplay.battle.engine.event.effect.json;

import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.EffectLookup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//	Kho effect trong bộ nhớ (dùng cho test hoặc công cụ). Game thật dùng EffectRegistry (nạp bởi EffectLoader). Nạp từ JSON (chuỗi hoặc file), tra theo id. Move / item / skill chỉ cần ghi id của effect.
//	Nạp nhiều file được; id trùng (kể cả giữa hai file) là lỗi. Nạp lỗi thì kho giữ nguyên như cũ, không nạp dở
public class EffectLibrary implements EffectLookup {

	private final EffectParser parser;
	private final Map<String, Effect> effects = new LinkedHashMap<>();

	public EffectLibrary(EffectParser parser) {
		this.parser = parser;
	}

	public void load(String json) {
		List<Effect> parsed = parser.parseAll(json);
		List<String> seen = new ArrayList<>();
		for (Effect effect : parsed) {
			if (effects.containsKey(effect.id()) || seen.contains(effect.id())) {
				throw new EffectParseException("effect " + effect.id(), "id bị trùng");
			}
			seen.add(effect.id());
		}
		for (Effect effect : parsed) {
			effects.put(effect.id(), effect);
		}
	}

	public void loadFile(Path file) throws IOException {
		try {
			load(Files.readString(file, StandardCharsets.UTF_8));
		} catch (JsonSyntaxException | EffectParseException e) {
			throw new IllegalArgumentException(file + " -> " + e.getMessage(), e);
		}
	}

	//	Thêm nhiều effect một lần: có id trùng (với kho hoặc trong chính danh sách) thì không thêm cái nào
	public void addAll(Collection<Effect> toAdd) {
		List<String> seen = new ArrayList<>();
		for (Effect effect : toAdd) {
			if (effects.containsKey(effect.id()) || seen.contains(effect.id())) {
				throw new EffectParseException("effect " + effect.id(), "id bị trùng");
			}
			seen.add(effect.id());
		}
		for (Effect effect : toAdd) {
			effects.put(effect.id(), effect);
		}
	}

	public EffectParser parser() {
		return parser;
	}

	@Override
	public Effect get(String id) {
		Effect effect = effects.get(id);
		if (effect == null) {
			throw new IllegalArgumentException("Không có effect \"" + id + "\"");
		}
		return effect;
	}

	@Override
	public boolean has(String id) {
		return effects.containsKey(id);
	}

	public Collection<Effect> all() {
		return List.copyOf(effects.values());
	}

	public void clear() {
		effects.clear();
	}
}
