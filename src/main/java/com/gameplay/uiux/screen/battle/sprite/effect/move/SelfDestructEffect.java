package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #120
public class SelfDestructEffect extends ImpactEffect {

	public SelfDestructEffect() {
		super(EffectPalette.GOLD, 250, 1000);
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
		double pulse = 0.5 + 0.5 * Math.sin(f * 40);
		Fx.glow(g, o.getX(), o.getY(), 30 * s * (0.5 + f), Color.WHITE, palette.bright(), 0.4 + 0.5 * pulse * f);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		double e = Fx.ease(Math.min(1, p * 1.8));
		Fx.glow(g, x, y, 100 * s * (0.3 + e), Color.WHITE, palette.bright(), 0.95 * Math.max(0, 1 - p * 2.4));
		Fx.star(g, x, y, 62 * s * e, 12, palette.bright(), palette.mid(), 0.85 * a);
		Fx.star(g, x, y, 38 * s * e, 8, palette.core(), palette.bright(), a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y + 8 * s, 14 * s + 90 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
		}
		Fx.sparks(g, x, y, 16, 120, Fx.clamp(p * 1.2), 60 * s, 40 * s, 3 * s, palette.bright());
	}

}
