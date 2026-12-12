package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #186
public class SweetKissEffect extends ImpactEffect {

	public SweetKissEffect() {
		super(EffectPalette.PINK, 250, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 2; k++) {
			double q = Fx.clamp(f * 1.2 - k * 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(q), 0.3);
			Fx.heart(g, pt.getX(), pt.getY(), (10 - k * 3) * s, palette.mid(), palette.core(), 0.95);
			Fx.glow(g, pt.getX(), pt.getY(), 12 * s, palette.core(), palette.mid(), 0.3);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.glow(g, x, y, 50 * s, palette.core(), palette.mid(), 0.35 * a);
		Fx.heart(g, x, y - 4 * s, 20 * s * e * (1 + 0.06 * Math.sin(p * 30)), palette.mid(), palette.core(), 0.95 * a);
		Fx.heart(g, x - 5 * s, y - 9 * s, 6 * s * e, Color.WHITE, palette.bright(), 0.7 * a);
		for (int i = 0; i < 10; i++) {
			double ang = Math.PI * 2 * i / 10 + p;
			double q = Fx.clamp((p - 0.15) / 0.8);
			double d = (24 + 30 * Fx.ease(q)) * s;
			Fx.heart(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.8, (3.5 + (i % 3)) * s, palette.bright(), palette.mid(), Math.sin(Math.PI * q) * 0.95);
		}
		Fx.ring(g, x, y, 56 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.8);
	}

}
