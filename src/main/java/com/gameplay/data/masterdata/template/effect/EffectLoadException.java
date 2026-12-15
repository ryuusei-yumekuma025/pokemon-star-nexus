package com.gameplay.data.masterdata.template.effect;

import java.util.List;

//	Nạp thư mục effect thất bại: gom MỌI lỗi của MỌI file để sửa một lượt, không phải chạy lại từng lỗi
public class EffectLoadException extends RuntimeException {

	private final List<String> problems;

	public EffectLoadException(List<String> problems) {
		super("Nạp effect thất bại (" + problems.size() + " lỗi):\n - " + String.join("\n - ", problems));
		this.problems = List.copyOf(problems);
	}

	public List<String> problems() {
		return problems;
	}
}