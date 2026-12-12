package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #21
public class SlamEffect extends ImpactEffect {

	public SlamEffect() {
		super(EffectPalette.NORMAL, 150, 620);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.22));
		Fx.glow(g, x, y + 16 * s, 42 * s * e, Color.BLACK, Color.BLACK, 0.35 * (1 - p));
		if (p < 0.5) {
			double by = (y - 80 * s) + 80 * s * e;
			g.setColor(Fx.alpha(palette.mid(), 0.9 * (1 - p * 1.6)));
			g.fill(new RoundRectangle2D.Double(x - 36 * s, by - 18 * s, 72 * s, 36 * s, 12 * s, 12 * s));
			g.setStroke(new BasicStroke((float) (2 * s)));
			g.setColor(Fx.alpha(palette.bright(), 1 - p * 1.6));
			g.draw(new RoundRectangle2D.Double(x - 36 * s, by - 18 * s, 72 * s, 36 * s, 12 * s, 12 * s));
		}
		if (p > 0.2) {
			double q = (p - 0.2) / 0.8;
			Fx.ring(g, x, y + 14 * s, 62 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.34);
			Fx.ring(g, x, y + 14 * s, 38 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.core(), 0.9 * (1 - q), 0.34);
			Fx.sparks(g, x, y + 12 * s, 12, 21, q, 40 * s, 16 * s, 2.5 * s, palette.bright());
		}
	}

}
