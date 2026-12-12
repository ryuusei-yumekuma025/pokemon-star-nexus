package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #3
public class DoubleSlapEffect extends ImpactEffect {

	public DoubleSlapEffect() {
		super(EffectPalette.NORMAL, 100, 560);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 2; k++) {
			double lt = p - k * 0.35;
			if (lt < 0 || lt > 0.4) {
				continue;
			}
			double q = lt / 0.4;
			double side = (k == 0) ? -1 : 1;
			double px = x + side * (34 * s * (1 - Fx.ease(Math.min(1, q * 2.5))) + 4 * s);
			double py = y - 4 * s;
			double a = 1 - q * 0.6;
			g.setColor(Fx.alpha(palette.mid(), a));
			g.fill(new Ellipse2D.Double(px - 12 * s, py - 13 * s, 24 * s, 26 * s));
			for (int f = 0; f < 4; f++) {
				g.fill(new Ellipse2D.Double(px - 12 * s + f * 6 * s, py - 21 * s, 5 * s, 10 * s));
			}
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(new Ellipse2D.Double(px - 12 * s, py - 13 * s, 24 * s, 26 * s));
			Fx.streak(g, px + side * 18 * s, py, px + side * 38 * s, py, 2.5 * s, palette, a * (1 - Fx.ease(Math.min(1, q * 2))));
			if (q > 0.35) {
				double w = (q - 0.35) / 0.65;
				Fx.star(g, x + side * 6 * s, y, 22 * s * (0.5 + 0.6 * Fx.ease(w)), 7, palette.mid(), palette.bright(), 1 - w);
			}
		}
	}

}
