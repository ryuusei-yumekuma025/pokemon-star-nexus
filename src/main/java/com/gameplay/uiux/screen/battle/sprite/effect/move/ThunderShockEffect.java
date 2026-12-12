package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #84
public class ThunderShockEffect extends ImpactEffect {

	public ThunderShockEffect() {
		super(EffectPalette.ELECTRIC, 300, 700);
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
		Fx.glow(g, pt.getX(), pt.getY(), 12 * s, Color.WHITE, palette.bright(), 0.85);
		for (int i = 0; i < 4; i++) {
			double ang = f * 30 + i * Math.PI / 2;
			Fx.bolt(g, pt.getX(), pt.getY(), pt.getX() + Math.cos(ang) * 14 * s, pt.getY() + Math.sin(ang) * 14 * s, 84 + i + (long) (f * 40), 3, 1.4 * s, palette, 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.45) / 0.55);
		double flash = Math.max(0, 1 - p * 3);
		Fx.glow(g, x, y, 46 * s, Color.WHITE, palette.bright(), 0.8 * flash);
		for (int i = 0; i < 3; i++) {
			double fl = (Math.sin(p * 40 + i * 2) > -0.2) ? 1 : 0.15;
			double bx = x + (i - 1) * 12 * s;
			Fx.bolt(g, bx + (i - 1) * 10 * s, y - 60 * s, bx, y + 8 * s, 84 + i * 7 + (long) (p * 12), 5, 2 * s, palette, 0.95 * a * fl);
		}
		Fx.star(g, x, y, 22 * s * (0.4 + Fx.ease(Math.min(1, p * 4))), 8, palette.bright(), palette.mid(), a);
		Fx.sparks(g, x, y, 10, 84, p, 30 * s, 16 * s, 2 * s, palette.core());
		Fx.ring(g, x, y + 8 * s, 34 * s * Fx.ease(p), 2.6 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.45);
	}

}
