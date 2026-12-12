package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #112
public class BarrierEffect extends ImpactEffect {

	public BarrierEffect() {
		super(EffectPalette.PSYCHIC, 200, 1000);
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
		double rise = Fx.ease(Math.min(1, p * 2.5));
		for (int i = -3; i <= 3; i++) {
			double bx = ox + i * 14 * s;
			double h = (60 - Math.abs(i) * 8) * s * rise;
			double top = oy + 26 * s - h;
			g.setPaint(new GradientPaint((float) bx, (float) top, Fx.alpha(palette.core(), 0.9 * a), (float) bx, (float) (oy + 26 * s), Fx.alpha(palette.mid(), 0.2 * a)));
			g.fill(new RoundRectangle2D.Double(bx - 4 * s, top, 8 * s, h, 6 * s, 6 * s));
			Fx.glow(g, bx, top, 7 * s, palette.core(), palette.bright(), 0.8 * a);
		}
		Fx.ring(g, ox, oy + 26 * s, 56 * s * rise, 3 * s, palette.bright(), 0.8 * a, 0.3);
	}

}
