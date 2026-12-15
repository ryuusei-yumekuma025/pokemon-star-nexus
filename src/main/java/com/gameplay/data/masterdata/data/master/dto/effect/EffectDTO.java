package com.gameplay.data.masterdata.data.master.dto.effect;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.json.EffectParser;

import java.util.LinkedHashMap;
import java.util.Map;

//	Một effect trong file JSON, giữ nguyên dạng thô (Map). Cú pháp effect (condition lồng nhau, args...) nằm ở EffectParser,
//	nên DTO không lặp lại từng trường; EffectParser kiểm tra khoá lạ, thiếu trường và báo lỗi kèm đường dẫn
public record EffectDTO(Map<String, Object> raw) {

	public EffectDTO {
		raw = (raw != null) ? Map.copyOf(new LinkedHashMap<>(raw)) : Map.of();
	}

	@JsonCreator
	public static EffectDTO of(Map<String, Object> raw) {
		return new EffectDTO(raw);
	}

	//	path: chỗ của effect trong dữ liệu, dùng để báo lỗi (vd. "fire.json[2]")
	public Effect create(EffectParser parser, String path) {
		return parser.parseEffect(raw, path);
	}
}
