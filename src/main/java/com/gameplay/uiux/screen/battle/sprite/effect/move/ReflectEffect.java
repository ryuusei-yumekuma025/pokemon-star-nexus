package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #115
public class ReflectEffect extends ImpactEffect {

	public ReflectEffect() {
		super(EffectPalette.PINK, 200, 1000);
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
		double rx = 38 * s * e;
		double ry = 52 * s * e;
		Ellipse2D.Double mirror = new Ellipse2D.Double(ox - rx, oy - ry, rx * 2, ry * 2);
		g.setPaint(new RadialGradientPaint(new Point2D.Double(ox - rx * 0.3, oy - ry * 0.3), (float) Math.max(rx, ry) * 1.4f, new float[]{0f, 0.7f, 1f},
				new Color[]{Fx.alpha(palette.core(), 0.55 * a), Fx.alpha(palette.bright(), 0.3 * a), Fx.alpha(palette.mid(), 0.5 * a)}));
		g.fill(mirror);
		g.setStroke(new BasicStroke((float) (4 * s)));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		g.draw(mirror);
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.setColor(Fx.alpha(Color.WHITE, a));
		g.draw(mirror);
		double sw = Fx.clamp((p - 0.3) / 0.5);
		if (sw > 0 && sw < 1) {
			Shape old = g.getClip();
			g.clip(mirror);
			double gx = ox - rx + 2 * rx * sw;
			Fx.streak(g, gx - 14 * s, oy + ry, gx + 14 * s, oy - ry, 8 * s, palette, 0.9 * Math.sin(Math.PI * sw));
			g.setClip(old);
		}
		double bounce = Fx.clamp((p - 0.5) / 0.4);
		if (bounce > 0) {
			Fx.sparks(g, ox + rx, oy, 8, 115, bounce, 20 * s, 18 * s, 2 * s, palette.core());
		}
	}

}
