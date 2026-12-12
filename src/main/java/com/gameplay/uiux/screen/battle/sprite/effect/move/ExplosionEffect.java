package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #153
public class ExplosionEffect extends ImpactEffect {

	public ExplosionEffect() {
		super(EffectPalette.FIRE, 300, 1300);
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
		double pulse = 0.5 + 0.5 * Math.sin(f * 50);
		Fx.glow(g, o.getX(), o.getY(), 36 * s * (0.5 + f), Color.WHITE, palette.bright(), 0.3 + 0.6 * pulse * f);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 1.7));
		Fx.glow(g, ox, oy, 92 * s * (0.4 + e), Color.WHITE, palette.bright(), 0.95 * Math.max(0, 1 - p * 2.2));
		Fx.glow(g, ox, oy - 10 * s * e, 78 * s * (0.4 + e), palette.core(), palette.mid(), 0.8 * a);
		double stem = Fx.ease(Math.min(1, p * 2));
		g.setPaint(new GradientPaint((float) ox, (float) (oy + 24 * s), Fx.alpha(palette.mid(), 0.7 * a), (float) ox, (float) (oy - 70 * s * stem), Fx.alpha(palette.bright(), 0.2 * a)));
		g.fill(new RoundRectangle2D.Double(ox - 12 * s, oy - 70 * s * stem, 24 * s, (24 + 70 * stem) * s, 14 * s, 14 * s));
		Fx.glow(g, ox, oy - 70 * s * stem, 46 * s * e, palette.bright(), palette.mid(), 0.7 * a);
		Fx.glow(g, ox - 26 * s * e, oy - 60 * s * stem, 28 * s * e, palette.bright(), palette.mid(), 0.55 * a);
		Fx.glow(g, ox + 26 * s * e, oy - 60 * s * stem, 28 * s * e, palette.bright(), palette.mid(), 0.55 * a);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.14);
			Fx.ring(g, ox, oy + 20 * s, 14 * s + 98 * s * Fx.ease(q), 7 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.3);
		}
		Fx.sparks(g, ox, oy, 20, 153, Fx.clamp(p * 1.3), 70 * s, 40 * s, 3 * s, palette.bright());
	}

}
