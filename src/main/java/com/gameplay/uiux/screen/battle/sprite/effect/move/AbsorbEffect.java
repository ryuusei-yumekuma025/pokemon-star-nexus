package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #71
public class AbsorbEffect extends ImpactEffect {

	public AbsorbEffect() {
		super(EffectPalette.GRASS, 350, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 7 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y, 36 * s, palette.mid(), palette.mid(), 0.3 * a);
		Random rnd = new Random(71);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp((p - 0.1 - rnd.nextDouble() * 0.3) / 0.55);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D from = new Point2D.Double(x + (rnd.nextDouble() - 0.5) * 20 * s, y + (rnd.nextDouble() - 0.5) * 20 * s);
			Point2D pt = Fx.arcPoint(from, o, Fx.ease(q), 0.3);
			Fx.glow(g, pt.getX(), pt.getY(), 6 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		double heal = Fx.clamp((p - 0.45) / 0.5);
		if (heal > 0 && heal < 1) {
			Fx.glow(g, o.getX(), o.getY(), 30 * s, palette.core(), palette.mid(), 0.5 * Math.sin(Math.PI * heal));
			double arm = 5 * s;
			double cy = o.getY() - 20 * s - 26 * s * heal;
			g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), Math.sin(Math.PI * heal)));
			g.draw(new Line2D.Double(o.getX() - arm, cy, o.getX() + arm, cy));
			g.draw(new Line2D.Double(o.getX(), cy - arm, o.getX(), cy + arm));
		}
	}

}
