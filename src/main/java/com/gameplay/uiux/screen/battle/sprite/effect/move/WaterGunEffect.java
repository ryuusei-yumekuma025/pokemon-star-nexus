package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #55
public class WaterGunEffect extends ImpactEffect {

	public WaterGunEffect() {
		super(EffectPalette.WATER, 380, 800);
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
			double off = Math.sin(q * 22 - f * 24) * 1.5 * s * Math.min(1, q * 3);
			double px = bp.getX() - bdy / blen * off;
			double py = bp.getY() + bdx / blen * off;
			if (i == 0) {
				bm.moveTo(px, py);
			} else {
				bm.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (5 * 1.9 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.4));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.88));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (5 * 0.34 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95));
		g.draw(bm);
		Point2D hd = Fx.lerp(o, tgt, head);
		Fx.glow(g, hd.getX(), hd.getY(), 5 * 1.6 * s, Color.WHITE, palette.bright(), 0.8);

		Random srnd = new Random(55);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp(head - srnd.nextDouble() * 0.4);
			Point2D sp = Fx.lerp(o, tgt, q);
			g.setColor(Fx.alpha(palette.core(), 0.85));
			g.fill(new Ellipse2D.Double(sp.getX() + (srnd.nextDouble() - 0.5) * 12 * s - 1.6 * s, sp.getY() + (srnd.nextDouble() - 0.5) * 12 * s - 1.6 * s, 3.2 * s, 3.2 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		double e = Fx.ease(Math.min(1, p * 3));
		for (int i = -3; i <= 3; i++) {
			double ang = -Math.PI / 2 + i * 0.28;
			double l = (22 - Math.abs(i) * 3) * s * e;
			Fx.streak(g, x + Math.cos(ang) * 6 * s, y + Math.sin(ang) * 6 * s, x + Math.cos(ang) * (6 * s + l), y + Math.sin(ang) * (6 * s + l), 2.4 * s, palette, 0.9 * a);
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			double dq = Fx.clamp(p * 1.5);
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * (6 * s + l) - 2 * s, y + Math.sin(ang) * (6 * s + l) + 12 * s * dq * dq - 2 * s, 4 * s, 4 * s));
		}
		Fx.ring(g, x, y + 4 * s, 34 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.4);
		Fx.glow(g, x, y, 28 * s, palette.core(), palette.mid(), 0.4 * a);
	}

}
