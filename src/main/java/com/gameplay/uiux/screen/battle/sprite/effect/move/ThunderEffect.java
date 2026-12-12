package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #87
public class ThunderEffect extends ImpactEffect {

	public ThunderEffect() {
		super(EffectPalette.ELECTRIC, 350, 1000);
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
		double ch = Fx.ease(f);
		double ty = y - 120 * s;
		Fx.glow(g, x, ty, 40 * s * ch, palette.mid(), palette.mid(), 0.6 * ch);
		Fx.glow(g, x - 30 * s, ty - 10 * s, 28 * s * ch, palette.mid(), palette.mid(), 0.5 * ch);
		Fx.glow(g, x + 34 * s, ty - 6 * s, 26 * s * ch, palette.mid(), palette.mid(), 0.5 * ch);
		if (f > 0.7) {
			Fx.bolt(g, x - 14 * s, ty, x, y - 60 * s, 87 + (long) (f * 30), 3, 1.4 * s, palette, 0.6);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.35) / 0.65);
		double flash = Math.max(0, 1 - p * 4);
		Fx.glow(g, x, y, 110 * s, Color.WHITE, palette.bright(), 0.95 * flash);
		double fl = (Math.sin(p * 34) > -0.3) ? 1 : 0.3;
		Fx.bolt(g, x - 14 * s, y - 120 * s, x, y + 6 * s, 87 + (long) (p * 10), 8, 4 * s, palette, 0.95 * a * fl);
		Fx.bolt(g, x + 10 * s, y - 96 * s, x + 4 * s, y + 6 * s, 870 + (long) (p * 10), 6, 2.4 * s, palette, 0.7 * a * fl);
		Fx.glow(g, x, y, 44 * s, palette.core(), palette.mid(), 0.6 * a);
		Fx.star(g, x, y, 40 * s * (0.4 + Fx.ease(Math.min(1, p * 3))), 10, palette.bright(), palette.mid(), a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y + 8 * s, 14 * s + 70 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
		}
		Fx.sparks(g, x, y, 16, 87, p, 50 * s, 26 * s, 2.4 * s, palette.core());
	}

}
