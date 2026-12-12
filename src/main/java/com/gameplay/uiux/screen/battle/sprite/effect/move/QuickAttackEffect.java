package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #98
public class QuickAttackEffect extends ImpactEffect {

	public QuickAttackEffect() {
		super(EffectPalette.NORMAL, 130, 560);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double q = Fx.ease(f);
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), q);
		for (int k = 1; k <= 6; k++) {
			Point2D tr = Fx.lerp(o, new Point2D.Double(x, y), Math.max(0, q - k * 0.05));
			Fx.glow(g, tr.getX(), tr.getY(), (14 - k * 1.6) * s, Color.WHITE, palette.mid(), 0.6 - k * 0.08);
		}
		Fx.glow(g, pt.getX(), pt.getY(), 12 * s, Color.WHITE, palette.bright(), 0.9);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.3) / 0.7);
		Point2D o = scene.origin();
		double hit = Fx.ease(Math.min(1, p * 4));
		Fx.star(g, x, y, 26 * s * (0.4 + hit), 8, palette.bright(), palette.mid(), a);
		Fx.ring(g, x, y, 36 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.9 * a, 0.7);
		double dx = x - o.getX();
		double dy = y - o.getY();
		double len = Math.max(1, Math.hypot(dx, dy));
		for (int c = -2; c <= 2; c++) {
			double off = c * 5 * s;
			double fade = a * (1 - Math.abs(c) * 0.18);
			Fx.streak(g, x - dx / len * 70 * s - dy / len * off, y - dy / len * 70 * s + dx / len * off, x - dy / len * off, y + dx / len * off, (3 - Math.abs(c) * 0.5) * s, palette, 0.8 * fade);
		}
		Fx.sparks(g, x, y, 8, 98, p, 26 * s, 12 * s, 2 * s, palette.core());
	}

}
