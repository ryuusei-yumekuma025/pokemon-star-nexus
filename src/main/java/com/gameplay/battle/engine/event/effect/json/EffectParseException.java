package com.gameplay.battle.engine.event.effect.json;

//	Lỗi nội dung effect trong JSON (đúng cú pháp nhưng sai ý nghĩa). path chỉ đúng chỗ sai, vd. effects[0].condition.and[1].type
public class EffectParseException extends RuntimeException {

	private final String path;

	public EffectParseException(String path, String message) {
		super(path + ": " + message);
		this.path = path;
	}

	public String path() {
		return path;
	}
}
