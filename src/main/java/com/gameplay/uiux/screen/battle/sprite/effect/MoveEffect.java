package com.gameplay.uiux.screen.battle.sprite.effect;

import java.awt.Graphics2D;

//	Hiệu ứng trên sân của một chiêu (đạn, tia, nổ...). Không giữ trạng thái: vẽ hoàn toàn theo thời gian đã trôi qua từ lúc bắt đầu
public interface MoveEffect {

	//	Thời gian từ lúc đòn bắn ra (launchMs) tới lúc chạm mục tiêu: lúc này mới hiện số sát thương / mục tiêu mới giật mình
	long impactAfterLaunchMs();

	//	Tổng thời lượng kể từ lúc bắt đầu (gồm cả pha nạp dài launchMs)
	long totalMs(EffectScene scene);

	void paint(Graphics2D g, EffectScene scene, long elapsedMs);
}