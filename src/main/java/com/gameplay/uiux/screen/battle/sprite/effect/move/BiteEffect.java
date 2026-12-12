package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #44
public class BiteEffect extends ImpactEffect {

	public BiteEffect() {
		super(EffectPalette.NORMAL, 100, 620);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double close = Fx.ease(Math.min(1, p / 0.3));
		double gap = 40 * s * (1 - close);
		double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
		for (int dir = -1; dir <= 1; dir += 2) {
			int teeth = 6;
			Path2D.Double jaw = new Path2D.Double();
			double base = y + dir * (gap + 28 * s);
			double tip = y + dir * (gap + 2 * s);
			jaw.moveTo(x - 30 * s, base);
			for (int i = 0; i < teeth; i++) {
				double tx = x - 30 * s + (i + 0.5) * 60 * s / teeth;
				jaw.lineTo(tx - 4 * s, tip + dir * 6 * s);
				jaw.lineTo(tx, tip);
				jaw.lineTo(tx + 4 * s, tip + dir * 6 * s);
			}
			jaw.lineTo(x + 30 * s, base);
			jaw.closePath();
			g.setColor(Fx.alpha(palette.core(), a));
			g.fill(jaw);
			g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.draw(jaw);
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			Fx.swish(g, x, y, 30 * s * Fx.ease(q), 20, 140, 3 * s, palette, 1 - q);
			Fx.swish(g, x, y, 30 * s * Fx.ease(q), 200, 140, 3 * s, palette, 1 - q);
			Fx.star(g, x, y, 20 * s * (0.5 + 0.6 * Fx.ease(q)), 8, palette.mid(), palette.bright(), 1 - q);
		}
	}

}
