package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #81
public class StringShotEffect extends ImpactEffect {

	public StringShotEffect() {
		super(EffectPalette.NORMAL, 380, 1100);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D tgt = new Point2D.Double(x, y);
		for (int c = -1; c <= 1; c++) {
			Path2D.Double th = new Path2D.Double();
			double head = Fx.ease(f);
			for (int i = 0; i <= 20; i++) {
				double q = head * i / 20.0;
				Point2D bp = Fx.lerp(o, tgt, q);
				double off = c * 5 * s * Math.sin(q * 6 + f * 10);
				double px = bp.getX();
				double py = bp.getY() + off;
				if (i == 0) {
					th.moveTo(px, py);
				} else {
					th.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.WHITE, 0.9));
			g.draw(th);
		}
		Point2D hd = Fx.lerp(o, tgt, Fx.ease(f));
		Fx.glow(g, hd.getX(), hd.getY(), 8 * s, Color.WHITE, palette.bright(), 0.8);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.6) / 0.4);
		double e = Fx.ease(Math.min(1, p * 2));
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Random rnd = new Random(81);
		for (int i = 0; i < 12; i++) {
			double a1 = rnd.nextDouble() * Math.PI * 2;
			double a2 = a1 + Math.PI * (0.6 + rnd.nextDouble() * 0.8);
			double r1 = 30 * s * e;
			double x1 = x + Math.cos(a1) * r1;
			double y1 = y + Math.sin(a1) * r1 * 1.2;
			double x2 = x + Math.cos(a2) * r1;
			double y2 = y + Math.sin(a2) * r1 * 1.2;
			g.setColor(Fx.alpha(Color.WHITE, 0.9 * a));
			g.draw(new Line2D.Double(x1, y1, x2, y2));
		}
		for (int ring = 1; ring <= 2; ring++) {
			double r = ring * 13 * s * e;
			g.setColor(Fx.alpha(palette.bright(), 0.6 * a));
			g.draw(new Ellipse2D.Double(x - r, y - r * 1.2, r * 2, r * 2.4));
		}
		Fx.glow(g, x, y, 24 * s, Color.WHITE, palette.mid(), 0.35 * a);
		for (int i = 0; i < 6; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			Fx.glow(g, x + Math.cos(ang) * 30 * s * e, y + Math.sin(ang) * 36 * s * e, 2.4 * s, Color.WHITE, palette.bright(), 0.8 * a);
		}
	}

}
