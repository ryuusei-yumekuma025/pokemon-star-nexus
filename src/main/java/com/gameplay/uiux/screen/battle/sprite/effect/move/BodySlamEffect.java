package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #34
public class BodySlamEffect extends ImpactEffect {

	public BodySlamEffect() {
		super(EffectPalette.NORMAL, 150, 720);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.22));
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		double h = 40 * s + 26 * s * (1 - e);
		double w = 60 * s - 6 * s * (1 - e);
		double cy = (y - 70 * s) + 70 * s * e;
		double sq = (p > 0.2 && p < 0.4) ? 1 - 0.35 * Math.sin((p - 0.2) / 0.2 * Math.PI) : 1;
		Fx.glow(g, x, y + 16 * s, 46 * s * e, Color.BLACK, Color.BLACK, 0.3 * a);
		if (p < 0.6) {
			g.setColor(Fx.alpha(palette.mid(), 0.75 * a));
			g.fill(new Ellipse2D.Double(x - w, cy - h * sq, 2 * w, 2 * h * sq));
			g.setStroke(new BasicStroke((float) (2.4 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(new Ellipse2D.Double(x - w, cy - h * sq, 2 * w, 2 * h * sq));
		}
		if (p > 0.2) {
			double q = (p - 0.2) / 0.8;
			for (int k = 0; k < 2; k++) {
				double u = Fx.clamp(q * 1.3 - k * 0.25);
				Fx.ring(g, x, y + 14 * s, 70 * s * Fx.ease(u), 7 * s * (1 - u) + 1, palette.bright(), 0.9 * (1 - u), 0.34);
			}
			Fx.sparks(g, x, y + 12 * s, 14, 34, q, 44 * s, 18 * s, 2.6 * s, palette.bright());
		}
	}

}
