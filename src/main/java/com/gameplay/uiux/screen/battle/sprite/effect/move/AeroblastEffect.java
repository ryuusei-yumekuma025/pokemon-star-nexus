package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #177
public class AeroblastEffect extends ImpactEffect {

	public AeroblastEffect() {
		super(EffectPalette.FLYING, 500, 1000);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		double dx = x - o.getX();
		double dy = y - o.getY();
		double len = Math.hypot(dx, dy);
		double ang = Math.atan2(dy, dx);
		for (int strand = 0; strand < 2; strand++) {
			Path2D.Double helix = new Path2D.Double();
			int n = 30;
			for (int i = 0; i <= n; i++) {
				double q = i / (double) n;
				double d = len * Fx.ease(f) * q;
				double off = Math.sin(q * 16 - f * 22 + strand * Math.PI) * (6 + 10 * q) * s;
				double px = o.getX() + Math.cos(ang) * d - Math.sin(ang) * off;
				double py = o.getY() + Math.sin(ang) * d + Math.cos(ang) * off;
				if (i == 0) {
					helix.moveTo(px, py);
				} else {
					helix.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.5));
			g.draw(helix);
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), 0.95));
			g.draw(helix);
		}
		Fx.glow(g, pt.getX(), pt.getY(), 16 * s, Color.WHITE, palette.bright(), 0.9);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 2.5));
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		Fx.glow(g, x, y, 70 * s * e, Color.WHITE, palette.bright(), 0.8 * Math.max(0, 1 - p * 2));
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.13);
			Fx.ring(g, x, y, 14 * s + 72 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.6);
		}
		for (int i = 0; i < 10; i++) {
			double ang = Math.PI * 2 * i / 10 + p * 2;
			Fx.swish(g, x, y, (22 + (i % 3) * 10) * s * e, Math.toDegrees(ang), 50, 2.6 * s, palette, 0.85 * a);
		}
	}

}
