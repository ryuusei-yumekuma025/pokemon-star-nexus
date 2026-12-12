package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #184
public class ScaryFaceEffect extends ImpactEffect {

	public ScaryFaceEffect() {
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
		double e = Fx.ease(Math.min(1, p * 2.5));
		Fx.glow(g, x, y, 70 * s * e, Color.BLACK, palette.mid(), 0.55 * a);
		Fx.ring(g, x, y, 56 * s * e, 4 * s, palette.bright(), 0.5 * a, 1);
		for (int side = -1; side <= 1; side += 2) {
			double ex = x + side * 18 * s;
			Path2D.Double eye = new Path2D.Double();
			eye.moveTo(ex - side * 14 * s, y - 14 * s - side * 4 * s * e);
			eye.lineTo(ex + side * 14 * s, y - 8 * s + side * 6 * s * e);
			eye.lineTo(ex + side * 8 * s, y - 2 * s);
			eye.lineTo(ex - side * 10 * s, y - 6 * s);
			eye.closePath();
			g.setColor(Fx.alpha(EffectPalette.FIRE.bright(), 0.95 * a));
			g.fill(eye);
			g.setColor(Fx.alpha(Color.BLACK, 0.95 * a));
			g.fill(new Ellipse2D.Double(ex - 2.5 * s, y - 10 * s, 5 * s, 5 * s));
		}
		Path2D.Double mouth = new Path2D.Double();
		int teeth = 6;
		mouth.moveTo(x - 26 * s, y + 14 * s);
		for (int i = 0; i < teeth; i++) {
			double px = x - 26 * s + (i + 0.5) * 52 * s / teeth;
			mouth.lineTo(px, y + 14 * s + (i % 2 == 0 ? 12 : 0) * s * e);
			mouth.lineTo(x - 26 * s + (i + 1) * 52 * s / teeth, y + 14 * s);
		}
		g.setColor(Fx.alpha(Color.WHITE, 0.9 * a));
		g.fill(mouth);
		g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.draw(new Line2D.Double(x - 28 * s, y + 14 * s, x + 28 * s, y + 14 * s));
		double shake = Math.sin(p * 50) * 1.6 * s * (1 - p);
		Fx.sparks(g, x + shake, y, 8, 184, p, 44 * s, 14 * s, 2 * s, palette.bright());
	}

}
