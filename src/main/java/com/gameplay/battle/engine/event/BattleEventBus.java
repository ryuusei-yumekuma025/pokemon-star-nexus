package com.gameplay.battle.engine.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

//	Nơi engine bắn sự kiện và các handler đăng ký nghe. Một trận dùng một bus.
//	- Handler của cùng một sự kiện chạy theo priority, bằng nhau thì theo thứ tự đăng ký
//	- Đăng ký hoặc gỡ handler ngay trong lúc đang bắn là an toàn: lần bắn đó vẫn dùng danh sách chụp lúc bắt đầu
//	- Handler bắn tiếp sự kiện khác được, nhưng lồng quá MAX_DEPTH tầng thì ném lỗi (tránh vòng lặp vô hạn)
//	- Handler ném lỗi thì lỗi đi thẳng lên chỗ gọi fire (lỗi logic phải thấy ngay, không nuốt)
public class BattleEventBus {

	public static final int MAX_DEPTH = 16;

	private static final class Registration {
		private final EventHandler handler;
		private final int priority;
		private final long order;

		private Registration(EventHandler handler, int priority, long order) {
			this.handler = handler;
			this.priority = priority;
			this.order = order;
		}
	}

	private final Map<BattleEvent, List<Registration>> registrations = new EnumMap<>(BattleEvent.class);
	private long nextOrder = 0;
	private int depth = 0;

	/*------------------------------------------------------------------------------------------------------------------
	.	Register																										*/

	public void register(BattleEvent event, EventHandler handler) {
		register(event, handler, EventPriority.NORMAL);
	}

	public void register(BattleEvent event, EventHandler handler, int priority) {
		Objects.requireNonNull(event, "event");
		Objects.requireNonNull(handler, "handler");
		List<Registration> list = registrations.computeIfAbsent(event, e -> new ArrayList<>());
		List<Registration> updated = new ArrayList<>(list);
		updated.add(new Registration(handler, priority, nextOrder++));
		updated.sort((a, b) -> a.priority != b.priority ? Integer.compare(a.priority, b.priority) : Long.compare(a.order, b.order));
		registrations.put(event, updated);						//	Thay danh sách mới, danh sách đang được duyệt không bị đổi
	}

	//	Gỡ handler khỏi mọi sự kiện đã đăng ký
	public void unregister(EventHandler handler) {
		for (Map.Entry<BattleEvent, List<Registration>> entry : registrations.entrySet()) {
			List<Registration> updated = new ArrayList<>(entry.getValue());
			updated.removeIf(r -> r.handler == handler);
			entry.setValue(updated);
		}
	}

	public void clear() {
		registrations.clear();
	}

	public int handlerCount(BattleEvent event) {
		List<Registration> list = registrations.get(event);
		return list == null ? 0 : list.size();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fire																											*/

	public void fire(EventContext context) {
		Objects.requireNonNull(context, "context");
		List<Registration> snapshot = registrations.get(context.event());
		if (snapshot == null || snapshot.isEmpty()) {
			return;
		}
		if (depth >= MAX_DEPTH) {
			throw new IllegalStateException("Sự kiện bắn lồng quá " + MAX_DEPTH + " tầng (nghi vòng lặp): " + context.event());
		}
		depth++;
		try {
			for (Registration registration : snapshot) {
				registration.handler.handle(context);
			}
		} finally {
			depth--;
		}
	}
}
