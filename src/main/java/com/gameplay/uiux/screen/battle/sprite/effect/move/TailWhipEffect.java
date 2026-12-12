package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #39
public class TailWhipEffect extends ImpactEffect {

	public TailWhipEffect() {
		super(EffectPalette.NORMAL, 120, 760);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
		double e = Fx.ease(Math.min(1, p / 0.35));
		Fx.swish(g, x, y + 8 * s, 40 * s, 170, -160 * e, 6 * s, palette, a);
		Fx.swish(g, x, y + 8 * s, 30 * s, 170, -120 * e, 2.5 * s, palette, a * 0.8);
		if (p > 0.3) {
			double q = (p - 0.3) / 0.7;
			for (int k = 0; k < 3; k++) {
				double u = Fx.clamp(q * 1.4 - k * 0.2);
				double ay = y - 26 * s + u * 40 * s;
				double ax = x + (k - 1) * 16 * s;
				double al = Math.sin(Math.PI * u);
				g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(new Color(110, 170, 255), al));
				g.draw(new Line2D.Double(ax - 7 * s, ay - 5 * s, ax, ay));
				g.draw(new Line2D.Double(ax + 7 * s, ay - 5 * s, ax, ay));
				g.draw(new Line2D.Double(ax - 7 * s, ay - 12 * s, ax, ay - 7 * s));
				g.draw(new Line2D.Double(ax + 7 * s, ay - 12 * s, ax, ay - 7 * s));
			}
		}
	}

}
