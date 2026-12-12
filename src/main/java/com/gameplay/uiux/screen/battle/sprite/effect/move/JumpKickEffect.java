package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #26
public class JumpKickEffect extends ImpactEffect {

	public JumpKickEffect() {
		super(EffectPalette.FIGHTING, 420, 620);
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
		for (int j = 6; j >= 0; j--) {
			double q = f - j * 0.045;
			if (q < 0) {
				continue;
			}
			Point2D pos = Fx.arcPoint(o, target, q, 80 * s);
			Fx.glow(g, pos.getX(), pos.getY(), (14 - j) * s, palette.core(), palette.mid(), 0.7 - j * 0.09);
		}
		Point2D head = Fx.arcPoint(o, target, f, 80 * s);
		Fx.fist(g, head.getX(), head.getY(), 0.8 * s, palette, 1, Math.PI * f * 2);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		Fx.swish(g, x, y, 34 * s, 150, -130 * e, 8 * s, palette, a);
		if (p > 0.2) {
			double q = (p - 0.2) / 0.8;
			Fx.star(g, x, y, 40 * s * (0.5 + 0.7 * Fx.ease(q)), 9, palette.mid(), palette.bright(), 1 - q);
			Fx.ring(g, x, y, 50 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
			Fx.sparks(g, x, y, 10, 26, q, 36 * s, 16 * s, 2.5 * s, palette.core());
		}
	}

}
