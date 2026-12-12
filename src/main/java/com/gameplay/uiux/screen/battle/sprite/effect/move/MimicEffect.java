package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #102
public class MimicEffect extends ImpactEffect {

	public MimicEffect() {
		super(EffectPalette.PSYCHIC, 250, 640);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 9 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p));
		double split = 30 * s * Fx.ease(Math.min(1, p * 2.2)) * (1 - Fx.ease(Math.max(0, (p - 0.55) / 0.45)));
		for (int side = -1; side <= 1; side += 2) {
			double cx = x + side * split;
			Fx.diamond(g, cx, y, 20 * s, 0, palette.mid(), palette.bright(), 0.5 * a);
			Fx.diamond(g, cx, y, 11 * s, 0, palette.core(), palette.bright(), 0.8 * a);
		}
		double merge = Fx.clamp((p - 0.6) / 0.4);
		if (merge > 0) {
			Fx.ring(g, x, y, 44 * s * Fx.ease(merge), 3 * s * (1 - merge) + 1, palette.core(), 0.9 * (1 - merge), 1);
			Fx.star(g, x, y, 22 * s * Fx.ease(merge), 4, palette.core(), palette.bright(), 1 - merge);
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.35 * a);
	}

}
