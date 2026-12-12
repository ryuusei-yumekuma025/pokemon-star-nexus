package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #56
public class HydroPumpEffect extends ImpactEffect {

	public HydroPumpEffect() {
		super(EffectPalette.WATER, 520, 1000);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D tgt = new Point2D.Double(x, y);
		double head = Fx.ease(f);
		double bdx = x - o.getX();
		double bdy = y - o.getY();
		double blen = Math.max(1, Math.hypot(bdx, bdy));
		Path2D.Double bm = new Path2D.Double();
		int bn = 28;
		for (int i = 0; i <= bn; i++) {
			double q = head * i / bn;
			Point2D bp = Fx.lerp(o, tgt, q);
			double off = Math.sin(q * 16 - f * 20) * 3 * s * Math.min(1, q * 3);
			double px = bp.getX() - bdy / blen * off;
			double py = bp.getY() + bdx / blen * off;
			if (i == 0) {
				bm.moveTo(px, py);
			} else {
				bm.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (14 * 1.9 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.4));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (14 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.88));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (14 * 0.34 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95));
		g.draw(bm);
		Point2D hd = Fx.lerp(o, tgt, head);
		Fx.glow(g, hd.getX(), hd.getY(), 14 * 1.6 * s, Color.WHITE, palette.bright(), 0.8);

		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp(head - i * 0.05);
			Point2D fp = Fx.lerp(o, tgt, q);
			Fx.glow(g, fp.getX(), fp.getY() + Math.sin(i * 2 + f * 30) * 8 * s, 6 * s, Color.WHITE, palette.bright(), 0.5);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 2.5));
		Fx.glow(g, x, y, 90 * s * e, Color.WHITE, palette.bright(), 0.8 * Math.max(0, 1 - p * 2));
		Random rnd = new Random(56);
		for (int i = 0; i < 16; i++) {
			double ang = Math.PI * 2 * i / 16 + rnd.nextDouble() * 0.2;
			double l = (30 + rnd.nextDouble() * 30) * s * e;
			Fx.streak(g, x + Math.cos(ang) * 10 * s, y + Math.sin(ang) * 10 * s, x + Math.cos(ang) * l, y + Math.sin(ang) * l * 0.8, 3.6 * s, palette, 0.85 * a);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y + 6 * s, 14 * s + 78 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.45);
		}
		for (int i = 0; i < 14; i++) {
			double ang = Math.PI * (1 + rnd.nextDouble());
			double sp = (20 + rnd.nextDouble() * 50) * s;
			double q = Fx.clamp(p * 1.3);
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q)));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * sp * q - 2.4 * s, y + Math.sin(ang) * sp * q * 1.4 + 40 * s * q * q - 2.4 * s, 4.8 * s, 4.8 * s));
		}
	}

}
