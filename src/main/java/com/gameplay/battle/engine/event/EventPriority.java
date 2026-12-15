package com.gameplay.battle.engine.event;

//	Thứ tự chạy khi nhiều handler cùng một sự kiện: số nhỏ chạy trước, bằng nhau thì theo thứ tự đăng ký
public final class EventPriority {

	public static final int COUNTER_UPDATE = -200;		//	Cập nhật số đếm, cooldown: phải xong trước khi effect đánh giá điều kiện
	public static final int NORMAL = 0;					//	Effect thường
	public static final int OBSERVER = 200;				//	Chỉ quan sát (log, giao diện): chạy sau cùng, thấy kết quả của effect

	private EventPriority() {
	}
}
