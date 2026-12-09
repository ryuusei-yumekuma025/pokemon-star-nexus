package com.gameplay.uiux.screen.battle.sprite.effect;

import java.awt.geom.Point2D;
import java.util.List;

//	Cảnh một hiệu ứng chiêu cần để vẽ (toạ độ màn hình, tính lại mỗi lần vẽ): origin = miệng / phía mặt hướng của người ra chiêu,
//	targets = tâm các mục tiêu, scale = cỡ sprite (1.0 ~ sprite cao 60px), launchMs = thời gian từ lúc bắt đầu tới lúc đòn bắn ra (hết anim nạp)
public record EffectScene(Point2D origin, List<Point2D> targets, double scale, long launchMs) {
}