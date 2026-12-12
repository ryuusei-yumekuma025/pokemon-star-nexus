package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #103
public class ScreechEffect extends ImpactEffect {

	public ScreechEffect() {
		super(EffectPalette.SILVER, 300, 720);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(f * 1.2 - k * 0.15);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), q);
			Fx.swish(g, pt.getX(), pt.getY(), (10 + k * 5) * s, -50, 100, 2.2 * s, palette, 0.8 * (1 - q * 0.4));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.12);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = 16 * s + 56 * s * Fx.ease(q);
			g.setStroke(new BasicStroke((float) (3 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * (1 - q)));
			Path2D.Double zig = new Path2D.Double();
			for (int i = 0; i <= 24; i++) {
				double ang = Math.PI * 2 * i / 24;
				double rr = r + ((i % 2 == 0) ? 5 : -5) * s;
				double px = x + Math.cos(ang) * rr;
				double py = y + Math.sin(ang) * rr * 0.8;
				if (i == 0) {
					zig.moveTo(px, py);
				} else {
					zig.lineTo(px, py);
				}
			}
			g.draw(zig);
		}
		Fx.glow(g, x, y, 30 * s, palette.core(), palette.mid(), 0.4 * a);
		Fx.sparks(g, x, y, 10, 103, p, 28 * s, 16 * s, 1.6 * s, palette.core());
	}

}
