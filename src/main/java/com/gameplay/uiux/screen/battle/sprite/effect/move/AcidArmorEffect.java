package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #151
public class AcidArmorEffect extends ImpactEffect {

	public AcidArmorEffect() {
		super(EffectPalette.POISON, 200, 1000);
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
		double e = Fx.ease(Math.min(1, p * 2.5));
		double rx = 42 * s * e;
		double ry = 52 * s * e;
		Ellipse2D.Double film = new Ellipse2D.Double(ox - rx, oy - ry, rx * 2, ry * 2);
		g.setPaint(new RadialGradientPaint(new Point2D.Double(ox, oy), (float) Math.max(rx, ry) + 1f, new float[]{0f, 0.7f, 1f},
				new Color[]{Fx.alpha(palette.core(), 0.05 * a), Fx.alpha(palette.bright(), 0.25 * a), Fx.alpha(palette.mid(), 0.6 * a)}));
		g.fill(film);
		g.setStroke(new BasicStroke((float) (3 * s)));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(film);
		Random rnd = new Random(151);
		for (int i = 0; i < 8; i++) {
			double ang = Math.PI * (0.15 + 0.7 * rnd.nextDouble());
			double q = Fx.clamp((p - 0.2 - rnd.nextDouble() * 0.3) / 0.5);
			double dx = Math.cos(ang) * rx;
			double dy = Math.sin(ang) * ry;
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q) * a));
			g.fill(new Ellipse2D.Double(ox + dx - 2 * s, oy + dy + q * 24 * s, 4 * s, 7 * s));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.fill(new Ellipse2D.Double(ox + dx - 3 * s, oy + dy - 3 * s, 6 * s, 6 * s));
		}
		for (int i = 0; i < 5; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			g.setStroke(new BasicStroke((float) (1.3 * s)));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			double bx = ox + (rnd.nextDouble() - 0.5) * 50 * s;
			double by = oy + 10 * s - 40 * s * q;
			g.draw(new Ellipse2D.Double(bx - 3 * s, by - 3 * s, 6 * s, 6 * s));
		}
	}

}
