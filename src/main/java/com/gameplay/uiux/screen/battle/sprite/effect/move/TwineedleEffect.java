package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #41
public class TwineedleEffect extends ImpactEffect {

	public TwineedleEffect() {
		super(EffectPalette.BUG, 360, 560);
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
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		for (int k = -1; k <= 1; k += 2) {
			double pk = Fx.clamp(f - (k > 0 ? 0.04 : 0));
			Point2D pos = Fx.arcPoint(o, target, pk, 18 * s);
			AffineTransform old = g.getTransform();
			g.translate(pos.getX(), pos.getY() + k * 7 * s * Math.sin(Math.PI * pk));
			g.rotate(ang);
			Fx.streak(g, -26 * s, 0, 0, 0, 1.6 * s, palette, 0.5);
			Fx.streak(g, -10 * s, 0, 10 * s, 0, 3 * s, palette, 1);
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = -1; k <= 1; k += 2) {
			double u = Fx.clamp(p * 1.5 - (k > 0 ? 0.25 : 0));
			Fx.star(g, x + k * 10 * s, y + k * 3 * s, 20 * s * (0.5 + 0.6 * Fx.ease(u)), 6, palette.mid(), palette.bright(), 1 - u);
			Fx.ring(g, x + k * 10 * s, y + k * 3 * s, 24 * s * Fx.ease(u), 2.5 * s * (1 - u) + 1, palette.bright(), 0.8 * (1 - u), 0.5);
		}
		Fx.glow(g, x, y, 26 * s, palette.core(), palette.mid(), 0.4 * a);
	}

}
