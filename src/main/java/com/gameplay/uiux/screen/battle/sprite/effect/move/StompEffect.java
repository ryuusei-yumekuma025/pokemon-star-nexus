package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #23
public class StompEffect extends ImpactEffect {

	public StompEffect() {
		super(EffectPalette.NORMAL, 130, 700);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.2));
		double sc = 1.6 - 0.6 * e;
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		double footY = y - 6 * s - (1 - e) * 60 * s;
		g.setColor(Fx.alpha(Color.BLACK, 0.3 * a * e));
		g.fill(new Ellipse2D.Double(x - 36 * s, y - 4 * s, 72 * s, 26 * s));
		if (p < 0.55) {
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.fill(new Ellipse2D.Double(x - 26 * s * sc, footY - 20 * s * sc, 52 * s * sc, 40 * s * sc));
			for (int k = 0; k < 3; k++) {
				g.fill(new Ellipse2D.Double(x + (k - 1) * 17 * s * sc - 6 * s * sc, footY - 30 * s * sc, 12 * s * sc, 12 * s * sc));
			}
			g.setStroke(new BasicStroke((float) (1.8 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(new Ellipse2D.Double(x - 26 * s * sc, footY - 20 * s * sc, 52 * s * sc, 40 * s * sc));
		}
		if (p > 0.18) {
			double q = (p - 0.18) / 0.82;
			Random rnd = new Random(230 + index);
			for (int k = 0; k < 7; k++) {
				double ang = Math.PI * 2 * k / 7 + rnd.nextDouble() * 0.3;
				double len = (24 + rnd.nextDouble() * 22) * s * Fx.ease(Math.min(1, q * 2));
				Fx.streak(g, x, y + 8 * s, x + Math.cos(ang) * len, y + 8 * s + Math.sin(ang) * len * 0.55, 2.2 * s, palette, 1 - q);
			}
			Fx.ring(g, x, y + 10 * s, 52 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.8 * (1 - q), 0.34);
		}
	}

}
