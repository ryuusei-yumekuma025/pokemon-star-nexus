package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #221 Sacred Fire: lửa thiêng, quả cầu lửa có đôi cánh vỗ bay tới, nổ thành ấn tròn vàng và các cột lửa bốc lên kèm lông vũ lửa
public class SacredFireEffect extends ImpactEffect {

	private static final Color GOLD_CORE = new Color(255, 244, 176);
	private static final Color GOLD_EDGE = new Color(255, 190, 70);

	public SacredFireEffect() {
		super(EffectPalette.FIRE, 560, 1300);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Charge																											*/

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		double s = scene.scale();
		double x = scene.origin().getX();
		double y = scene.origin().getY();
		Fx.glow(g, x, y, 34 * s * (0.4 + 0.6 * p), GOLD_CORE, palette.mid(), 0.45 + 0.45 * p);
		for (int i = 0; i < 6; i++) {
			double ang = Math.PI * 2 * i / 6 + p * 3;
			double d = 38 * s * (1 - p) + 6 * s;
			Fx.glow(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.8, 4 * s, GOLD_CORE, palette.bright(), 0.9 * p);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Flight																											*/

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		Point2D o = scene.origin();
		Point2D tgt = new Point2D.Double(target.getX(), target.getY());
		Point2D pt = Fx.arcPoint(o, tgt, Fx.ease(f), 0.12);
		double angle = Math.atan2(tgt.getY() - o.getY(), tgt.getX() - o.getX());

		//	Vệt lửa phía sau
		for (int k = 6; k >= 1; k--) {
			Point2D tr = Fx.arcPoint(o, tgt, Fx.ease(Math.max(0, f - k * 0.04)), 0.12);
			double r = (22 - k * 2.6) * s;
			Fx.glow(g, tr.getX(), tr.getY(), r, k < 3 ? GOLD_CORE : palette.core(), palette.mid(), 0.6 - k * 0.07);
		}

		//	Đôi cánh vỗ hai bên thân (vỗ theo thời gian)
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(angle);
		double flap = Math.sin(f * 26) * 0.35;
		for (int side = -1; side <= 1; side += 2) {
			AffineTransform w = g.getTransform();
			g.rotate(side * (1.0 + flap));
			Path2D.Double wing = new Path2D.Double();
			wing.moveTo(0, 0);
			wing.quadTo(-8 * s, -16 * s, -34 * s, -22 * s);
			wing.quadTo(-22 * s, -10 * s, -30 * s, -4 * s);
			wing.quadTo(-16 * s, -2 * s, -22 * s, 6 * s);
			wing.quadTo(-8 * s, 2 * s, 0, 0);
			g.setPaint(new GradientPaint(0, 0, Fx.alpha(GOLD_CORE, 0.95), (float) (-34 * s), (float) (-22 * s), Fx.alpha(palette.mid(), 0.75)));
			g.fill(wing);
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(GOLD_EDGE, 0.95));
			g.draw(wing);
			g.setTransform(w);
		}
		g.setTransform(old);

		//	Thân: quả cầu lửa có lõi vàng
		Fx.glow(g, pt.getX(), pt.getY(), 26 * s, palette.bright(), palette.mid(), 0.7);
		Fx.glow(g, pt.getX(), pt.getY(), 13 * s, Color.WHITE, GOLD_CORE, 0.95);
		Random rnd = new Random(221);
		for (int i = 0; i < 8; i++) {
			double ang = f * 20 + i * Math.PI / 4;
			Fx.glow(g, pt.getX() + Math.cos(ang) * 17 * s, pt.getY() + Math.sin(ang) * 14 * s, 3.2 * s, GOLD_CORE, palette.bright(), 0.8);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Impact																											*/

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		double rise = Fx.ease(Math.min(1, p * 2.2));
		double gy = y + 16 * s;

		//	Ánh sáng chói lúc chạm
		Fx.glow(g, x, y, 110 * s * (0.4 + rise), Color.WHITE, GOLD_EDGE, 0.85 * Math.max(0, 1 - p * 2.4));

		//	Ấn lửa thiêng dưới chân: vòng đôi vàng + tia xoay chậm
		double sealR = 52 * s * Fx.ease(Math.min(1, p * 3));
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(GOLD_EDGE, 0.9 * a));
		g.draw(new Ellipse2D.Double(x - sealR, gy - sealR * 0.38, sealR * 2, sealR * 0.76));
		double inner = sealR * 0.72;
		g.setColor(Fx.alpha(GOLD_CORE, 0.8 * a));
		g.draw(new Ellipse2D.Double(x - inner, gy - inner * 0.38, inner * 2, inner * 0.76));
		g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int i = 0; i < 8; i++) {
			double ang = p * 2 + Math.PI * 2 * i / 8;
			g.setColor(Fx.alpha(GOLD_CORE, 0.75 * a));
			g.draw(new Line2D.Double(x + Math.cos(ang) * inner, gy + Math.sin(ang) * inner * 0.38,
					x + Math.cos(ang) * sealR, gy + Math.sin(ang) * sealR * 0.38));
		}

		//	Cột lửa bốc lên (lõi vàng, ngoài đỏ cam)
		Random rnd = new Random(2210);
		for (int i = 0; i < 9; i++) {
			double bx = x + (i - 4) * 9 * s + (rnd.nextDouble() - 0.5) * 5 * s;
			double h = (46 + rnd.nextDouble() * 38) * s * rise * (0.75 + 0.25 * Math.sin(p * 24 + i * 1.7));
			double w = (7 + (4 - Math.abs(i - 4)) * 1.2) * s;
			Path2D.Double fl = new Path2D.Double();
			fl.moveTo(bx - w, gy);
			fl.quadTo(bx - w * 1.1, gy - h * 0.55, bx + Math.sin(p * 18 + i) * 4 * s, gy - h);
			fl.quadTo(bx + w * 1.1, gy - h * 0.55, bx + w, gy);
			fl.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.fill(fl);
			Path2D.Double core = new Path2D.Double();
			core.moveTo(bx - w * 0.5, gy);
			core.quadTo(bx - w * 0.55, gy - h * 0.4, bx, gy - h * 0.72);
			core.quadTo(bx + w * 0.55, gy - h * 0.4, bx + w * 0.5, gy);
			core.closePath();
			g.setColor(Fx.alpha(GOLD_CORE, 0.92 * a));
			g.fill(core);
		}

		//	Lông vũ lửa bay lên và trôi
		for (int i = 0; i < 12; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double fx = x + (rnd.nextDouble() - 0.5) * 80 * s + Math.sin(q * 5 + i) * 8 * s;
			double fy = gy - 14 * s - 90 * s * q;
			AffineTransform old = g.getTransform();
			g.translate(fx, fy);
			g.rotate(Math.sin(q * 6 + i) * 0.7);
			g.setColor(Fx.alpha(i % 2 == 0 ? GOLD_CORE : palette.bright(), 0.9 * Math.sin(Math.PI * q)));
			g.fill(new Ellipse2D.Double(-2 * s, -6 * s, 4 * s, 12 * s));
			g.setTransform(old);
		}

		//	Sóng lửa lan ra
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.14);
			Fx.ring(g, x, gy, 14 * s + 74 * s * Fx.ease(q), 5 * s * (1 - q) + 1, k % 2 == 0 ? GOLD_EDGE : palette.bright(), 0.9 * (1 - q), 0.38);
		}
		Fx.sparks(g, x, y, 14, 2211, p, 54 * s, 24 * s, 2.4 * s, GOLD_CORE);
	}
}