package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #144
public class TransformEffect extends ImpactEffect {

	public TransformEffect() {
		super(EffectPalette.SILVER, 200, 1000);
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
		return;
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

		double a = Math.sin(Math.PI * Math.min(1, p));
		double morph = Fx.ease(Math.min(1, p * 1.4));
		double w = (20 + 16 * Math.sin(morph * Math.PI)) * s;
		double h = 30 * s;
		g.setColor(Fx.alpha(palette.core(), 0.7 * a));
		g.fill(new Ellipse2D.Double(ox - w, oy - h, w * 2, h * 2));
		double w2 = (36 - 16 * morph) * s;
		g.setColor(Fx.alpha(palette.bright(), 0.55 * a));
		g.fill(new RoundRectangle2D.Double(ox - w2, oy - h * (0.7 + 0.3 * morph), w2 * 2, h * 2 * (0.7 + 0.3 * morph), 12 * s, 12 * s));
		for (int i = 0; i < 3; i++) {
			double q = Fx.clamp(p * 1.5 - i * 0.15);
			Fx.ring(g, ox, oy, 12 * s + 50 * s * Fx.ease(q), 3 * s * (1 - q) + 1, i % 2 == 0 ? palette.core() : palette.bright(), 0.9 * (1 - q), 1.2);
		}
		double flick = Math.sin(p * 40) > 0 ? 0.6 : 0.2;
		Fx.glow(g, ox, oy, 52 * s, palette.core(), palette.mid(), flick * a);
	}

}
