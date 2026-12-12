package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #158
public class HyperFangEffect extends ImpactEffect {

	public HyperFangEffect() {
		super(EffectPalette.NORMAL, 150, 760);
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
		double close = Fx.ease(Math.min(1, p / 0.22));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double gap = 40 * s * (1 - close) + 3 * s;
		for (int side = -1; side <= 1; side += 2) {
			double cy = y + side * gap;
			for (int k = -2; k <= 2; k++) {
				double fx = x + k * 11 * s;
				double len = (k == 0 ? 20 : 14) * s;
				Path2D.Double fang = new Path2D.Double();
				fang.moveTo(fx - 5 * s, cy);
				fang.lineTo(fx + 5 * s, cy);
				fang.lineTo(fx, cy - side * len);
				fang.closePath();
				g.setColor(Fx.alpha(palette.core(), 0.95 * a));
				g.fill(fang);
				g.setStroke(new BasicStroke((float) (1.4 * s)));
				g.setColor(Fx.alpha(palette.mid(), a));
				g.draw(fang);
			}
		}
		if (p > 0.18) {
			double q = (p - 0.18) / 0.82;
			Fx.star(g, x, y, 34 * s * (0.5 + 0.7 * Fx.ease(q)), 12, palette.bright(), palette.mid(), 1 - q);
			Fx.ring(g, x, y, 48 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
		}
	}

}
