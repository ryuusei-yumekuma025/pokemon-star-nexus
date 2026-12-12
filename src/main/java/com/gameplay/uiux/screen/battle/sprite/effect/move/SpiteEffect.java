package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #180
public class SpiteEffect extends ImpactEffect {

	public SpiteEffect() {
		super(EffectPalette.DARK, 250, 1100);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 9 * s, palette.core(), palette.mid(), 0.6);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, x, y, 60 * s * e, Color.BLACK, palette.mid(), 0.7 * a);
		Fx.glow(g, x, y, 40 * s * e, palette.mid(), palette.mid(), 0.5 * a);
		g.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Random rnd = new Random(180);
		for (int i = 0; i < 7; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double l = (20 + rnd.nextDouble() * 24) * s * e;
			Path2D.Double crack = new Path2D.Double();
			crack.moveTo(x, y);
			double cx = x;
			double cy = y;
			for (int k = 1; k <= 4; k++) {
				cx += Math.cos(ang + (rnd.nextDouble() - 0.5) * 0.8) * l / 4;
				cy += Math.sin(ang + (rnd.nextDouble() - 0.5) * 0.8) * l / 4;
				crack.lineTo(cx, cy);
			}
			g.setColor(Fx.alpha(EffectPalette.FIRE.mid(), 0.9 * a));
			g.draw(crack);
		}
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - 0.2 - rnd.nextDouble() * 0.3) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 36 * s;
			double by = y + 8 * s + 40 * s * q;
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * Math.sin(Math.PI * q)));
			g.draw(new Line2D.Double(bx - 4 * s, by, bx + 4 * s, by));
		}
	}

}
