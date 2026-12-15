package com.gameplay.battle.engine.event.effect.json;

//	JSON sai cú pháp, kèm dòng và cột để sửa file
public class JsonSyntaxException extends RuntimeException {

	private final int line;
	private final int column;

	public JsonSyntaxException(String message, int line, int column) {
		super("JSON sai cú pháp (dòng " + line + ", cột " + column + "): " + message);
		this.line = line;
		this.column = column;
	}

	public int line() {
		return line;
	}

	public int column() {
		return column;
	}
}
