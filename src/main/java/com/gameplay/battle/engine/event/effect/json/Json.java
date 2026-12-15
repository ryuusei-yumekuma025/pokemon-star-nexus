package com.gameplay.battle.engine.event.effect.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//	Đọc JSON thành Map (giữ thứ tự khoá) / List / String / Long / Double / Boolean / null, không cần thư viện ngoài.
//	Chuẩn JSON, không cho dấu phẩy thừa, không có chú thích. Sai thì ném JsonSyntaxException có dòng và cột
public final class Json {

	private final String text;
	private int pos = 0;

	private Json(String text) {
		this.text = text;
	}

	public static Object parse(String text) {
		Json reader = new Json(text == null ? "" : text);
		reader.skipWhitespace();
		Object value = reader.readValue();
		reader.skipWhitespace();
		if (reader.pos < reader.text.length()) {
			throw reader.error("Còn dữ liệu thừa sau giá trị JSON");
		}
		return value;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Đọc giá trị																										*/

	private Object readValue() {
		if (pos >= text.length()) {
			throw error("JSON kết thúc sớm");
		}
		char c = text.charAt(pos);
		return switch (c) {
			case '{' -> readObject();
			case '[' -> readArray();
			case '"' -> readString();
			case 't' -> readWord("true", Boolean.TRUE);
			case 'f' -> readWord("false", Boolean.FALSE);
			case 'n' -> readWord("null", null);
			default -> {
				if (c == '-' || (c >= '0' && c <= '9')) {
					yield readNumber();
				}
				throw error("Ký tự không hợp lệ '" + c + "'");
			}
		};
	}

	private Map<String, Object> readObject() {
		Map<String, Object> map = new LinkedHashMap<>();
		pos++;
		skipWhitespace();
		if (peek() == '}') {
			pos++;
			return map;
		}
		while (true) {
			skipWhitespace();
			if (peek() != '"') {
				throw error("Khoá phải là chuỗi trong dấu nháy kép");
			}
			String key = readString();
			skipWhitespace();
			expect(':');
			skipWhitespace();
			if (map.containsKey(key)) {
				throw error("Khoá \"" + key + "\" bị lặp");
			}
			map.put(key, readValue());
			skipWhitespace();
			char next = peek();
			pos++;
			if (next == '}') {
				return map;
			}
			if (next != ',') {
				pos--;
				throw error("Cần ',' hoặc '}'");
			}
		}
	}

	private List<Object> readArray() {
		List<Object> list = new ArrayList<>();
		pos++;
		skipWhitespace();
		if (peek() == ']') {
			pos++;
			return list;
		}
		while (true) {
			skipWhitespace();
			list.add(readValue());
			skipWhitespace();
			char next = peek();
			pos++;
			if (next == ']') {
				return list;
			}
			if (next != ',') {
				pos--;
				throw error("Cần ',' hoặc ']'");
			}
		}
	}

	private String readString() {
		StringBuilder sb = new StringBuilder();
		pos++;
		while (true) {
			if (pos >= text.length()) {
				throw error("Chuỗi chưa đóng dấu nháy");
			}
			char c = text.charAt(pos++);
			if (c == '"') {
				return sb.toString();
			}
			if (c == '\n') {
				pos--;
				throw error("Chuỗi bị xuống dòng giữa chừng");
			}
			if (c != '\\') {
				sb.append(c);
				continue;
			}
			if (pos >= text.length()) {
				throw error("Chuỗi chưa đóng dấu nháy");
			}
			char escaped = text.charAt(pos++);
			switch (escaped) {
				case '"', '\\', '/' -> sb.append(escaped);
				case 'b' -> sb.append('\b');
				case 'f' -> sb.append('\f');
				case 'n' -> sb.append('\n');
				case 'r' -> sb.append('\r');
				case 't' -> sb.append('\t');
				case 'u' -> {
					if (pos + 4 > text.length()) {
						throw error("Mã \\u thiếu chữ số");
					}
					try {
						sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
					} catch (NumberFormatException e) {
						throw error("Mã \\u không hợp lệ");
					}
					pos += 4;
				}
				default -> throw error("Escape không hợp lệ \\" + escaped);
			}
		}
	}

	private Object readNumber() {
		int start = pos;
		if (peek() == '-') {
			pos++;
		}
		while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
			pos++;
		}
		boolean decimal = false;
		if (pos < text.length() && text.charAt(pos) == '.') {
			decimal = true;
			pos++;
			while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
				pos++;
			}
		}
		if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
			decimal = true;
			pos++;
			if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
				pos++;
			}
			while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
				pos++;
			}
		}
		String token = text.substring(start, pos);
		try {
			return decimal ? (Object) Double.valueOf(token) : (Object) Long.valueOf(token);
		} catch (NumberFormatException e) {
			pos = start;
			throw error("Số không hợp lệ \"" + token + "\"");
		}
	}

	private Object readWord(String word, Object value) {
		if (!text.startsWith(word, pos)) {
			throw error("Ký tự không hợp lệ, có phải ý bạn là " + word + "?");
		}
		pos += word.length();
		return value;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Tiện ích																										*/

	private void skipWhitespace() {
		while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
			pos++;
		}
	}

	private char peek() {
		if (pos >= text.length()) {
			throw error("JSON kết thúc sớm");
		}
		return text.charAt(pos);
	}

	private void expect(char c) {
		if (peek() != c) {
			throw error("Cần '" + c + "'");
		}
		pos++;
	}

	private JsonSyntaxException error(String message) {
		int line = 1;
		int column = 1;
		for (int i = 0; i < Math.min(pos, text.length()); i++) {
			if (text.charAt(i) == '\n') {
				line++;
				column = 1;
			} else {
				column++;
			}
		}
		return new JsonSyntaxException(message, line, column);
	}
}
