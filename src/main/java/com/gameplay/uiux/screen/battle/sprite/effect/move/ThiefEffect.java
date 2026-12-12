package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #168
public class ThiefEffect extends ImpactEffect {

	public ThiefEffect() {
		super(EffectPalette.DARK, 150, 1000);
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
		Point2D o = scene.origin();
		double e = Fx.ease(Math.min(1, p / 0.25));
		double a = 1 - Fx.clamp((p - 0.35) / 0.3);
		for (int c = -1; c <= 1; c++) {
			double w = (3.4 - Math.abs(c)) * s;
			Fx.streak(g, x - 34 * s + c * 6 * s, y - 28 * s + c * 3 * s, x - 34 * s + 68 * s * e + c * 6 * s, y + 28 * s * e - 28 * s + c * 3 * s, w, palette, 0.9 * a);
		}
		Fx.glow(g, x, y, 40 * s, palette.mid(), palette.mid(), 0.4 * a);
		double steal = Fx.clamp((p - 0.3) / 0.55);
		if (steal > 0 && steal < 1) {
			Point2D pt = Fx.arcPoint(new Point2D.Double(x, y), o, Fx.ease(steal), 0.3);
			Fx.diamond(g, pt.getX(), pt.getY(), 8 * s, steal * 8, Color.WHITE, EffectPalette.GOLD.mid(), 0.95);
			Fx.glow(g, pt.getX(), pt.getY(), 14 * s, Color.WHITE, EffectPalette.GOLD.bright(), 0.5);
			for (int k = 1; k <= 4; k++) {
				Point2D tr = Fx.arcPoint(new Point2D.Double(x, y), o, Fx.ease(Math.max(0, steal - k * 0.05)), 0.3);
				Fx.star(g, tr.getX(), tr.getY(), 3 * s, 4, Color.WHITE, EffectPalette.GOLD.bright(), 0.6 / k);
			}
		}
	}

}
