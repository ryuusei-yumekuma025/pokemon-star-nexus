package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #176
public class Conversion2Effect extends ImpactEffect {

	public Conversion2Effect() {
		super(EffectPalette.SILVER, 200, 1100);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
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
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		double r = 40 * s * Fx.ease(Math.min(1, p * 2.4));
		double spin = p * 5;
		Color[] cols = {EffectPalette.WATER.bright(), EffectPalette.GRASS.bright(), EffectPalette.FIRE.bright()};
		for (int i = 0; i < 3; i++) {
			double start = Math.toDegrees(spin) + i * 120;
			g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(cols[i], 0.9 * a));
			g.draw(new Arc2D.Double(ox - r, oy - r * 0.9, r * 2, r * 1.8, start, 90, Arc2D.OPEN));
			double ea = Math.toRadians(start + 90);
			double hx = ox + Math.cos(ea) * r;
			double hy = oy - Math.sin(ea) * r * 0.9;
			AffineTransform old = g.getTransform();
			g.translate(hx, hy);
			g.rotate(-ea + Math.PI / 2 + Math.PI);
			g.setColor(Fx.alpha(cols[i], a));
			g.fill(new Polygon(new int[]{(int) (-5 * s), (int) (5 * s), 0}, new int[]{0, 0, (int) (-9 * s)}, 3));
			g.setTransform(old);
		}
		Fx.glow(g, ox, oy, 26 * s, Color.WHITE, palette.mid(), 0.4 * a);
		Fx.star(g, ox, oy, 10 * s, 4, Color.WHITE, palette.bright(), 0.9 * a);
	}

}
