package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

//	Khung chung của hiệu ứng theo "kiểu" (đạn, tia, đòn đánh, luồng, sóng, hào quang): nạp -> bay -> chạm.
//	Từng chiêu chỉ khác nhau ở kiểu + bảng màu + vài tham số, nên thêm chiêu mới không cần viết class mới
public abstract class ArchetypeEffect implements MoveEffect {

	protected final EffectPalette palette;

	protected ArchetypeEffect(EffectPalette palette) {
		this.palette = palette;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Điểm mở rộng																									*/

	protected abstract long flightMs();

	protected abstract long impactMs();

	protected abstract void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t);

	protected abstract void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t);

	//	Pha nạp: quầng sáng tụ lại ở miệng
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		double s = scene.scale();
		double pulse = 0.85 + 0.15 * Math.sin(p * 18);
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * s * (0.35 + 0.65 * p) * pulse, palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	@Override
	public long impactAfterLaunchMs() {
		return flightMs();
	}

	@Override
	public long totalMs(EffectScene scene) {
		return scene.launchMs() + flightMs() + impactMs();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public final void paint(Graphics2D g, EffectScene scene, long elapsedMs) {
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		Paint oldPaint = g.getPaint();
		AffineTransform oldTransform = g.getTransform();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		render(g, scene, elapsedMs);

		g.setTransform(oldTransform);
		g.setPaint(oldPaint);
		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		long t = elapsedMs - launch;
		for (int i = 0; i < scene.targets().size(); i++) {
			Point2D target = scene.targets().get(i);
			if (t < flightMs()) {
				paintFlight(g, scene, target, i, t);
			} else {
				paintImpact(g, scene, target, i, t - flightMs());
			}
		}
	}
}
