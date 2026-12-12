package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #136
public class HighJumpKickEffect extends ImpactEffect {

	public HighJumpKickEffect() {
		super(EffectPalette.FIGHTING, 200, 700);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double fall = Fx.ease(Math.min(1, p / 0.22));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double sx = x - 34 * s * (1 - fall);
		double sy = y - 90 * s * (1 - fall);
		if (p < 0.3) {
			Fx.streak(g, x - 40 * s, y - 100 * s, sx, sy, 8 * s, palette, 0.9);
			Fx.fist(g, sx, sy, 1.2 * s, palette, 1, 2.1);
		}
		if (p > 0.18) {
			double q = (p - 0.18) / 0.82;
			Fx.star(g, x, y, 48 * s * (0.4 + 0.7 * Fx.ease(q)), 10, palette.bright(), palette.mid(), a);
			Fx.ring(g, x, y + 8 * s, 18 * s + 60 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
			Fx.sparks(g, x, y, 12, 136, q, 36 * s, 20 * s, 2.6 * s, palette.core());
			for (int i = -1; i <= 1; i += 2) {
				Fx.streak(g, x + i * 6 * s, y, x + i * 56 * s * Fx.ease(q), y + 8 * s, 3 * s, palette, 0.8 * (1 - q));
			}
		}
	}

}
