package com.gameplay.uiux.screen.battle.move;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

//	Nạp (và nhớ) icon từ resource /assets/<path> rồi vẽ vuông vức ở giữa một điểm; không có ảnh thì bỏ qua, không làm hỏng giao diện
public class HexIcon {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private static final String ROOT = "/assets/";

	private static final Map<String, BufferedImage> CACHE = new HashMap<>();	//	null = đã thử nạp mà không có ảnh

	private static final Map<String, BufferedImage> TINTED = new HashMap<>();	//	Bản đã nhuộm một màu và làm dày nét, theo (đường dẫn, màu, độ dày)

	private final BufferedImage image;
	private final String path;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	path: đường dẫn trong resources/assets (vd. "ui/battle/icon/combat.png"); null hoặc không có ảnh thì icon rỗng
	public HexIcon(String path) {
		this.path = path;
		this.image = (path == null) ? null : load(path);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public boolean isEmpty() {
		return image == null;
	}

	//	Vẽ vừa khung size x size, tâm tại (cx, cy), giữ tỉ lệ ảnh
	public void paint(Graphics2D g, int cx, int cy, int size) {
		if (image == null) {
			return;
		}

		double scale = Math.min((double) size / image.getWidth(), (double) size / image.getHeight());
		int w = (int) Math.round(image.getWidth() * scale);
		int h = (int) Math.round(image.getHeight() * scale);

		Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(image, cx - w / 2, cy - h / 2, w, h, null);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				oldInterpolation == null ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : oldInterpolation);
	}

	//	Vẽ icon như một hình bóng một màu (tint) với nét dày thêm thickness px (tính trên ảnh gốc); ảnh chỉ cần kênh alpha đúng
	public void paintTinted(Graphics2D g, int cx, int cy, int size, Color tint, int thickness) {
		if (image == null) {
			return;
		}

		BufferedImage tinted = tintedOf(tint, thickness);
		double scale = Math.min((double) size / tinted.getWidth(), (double) size / tinted.getHeight());
		int w = (int) Math.round(tinted.getWidth() * scale);
		int h = (int) Math.round(tinted.getHeight() * scale);

		Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(tinted, cx - w / 2, cy - h / 2, w, h, null);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				oldInterpolation == null ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : oldInterpolation);
	}

	private synchronized BufferedImage tintedOf(Color tint, int thickness) {
		String key = path + "|" + tint.getRGB() + "|" + thickness;
		BufferedImage cached = TINTED.get(key);
		if (cached != null) {
			return cached;
		}

		int w = image.getWidth();
		int h = image.getHeight();
		int[] alpha = new int[w * h];
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				alpha[y * w + x] = image.getRGB(x, y) >>> 24;
			}
		}

		int[] grown = (thickness > 0) ? dilate(alpha, w, h, thickness) : alpha;
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		int rgb = tint.getRGB() & 0x00FFFFFF;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				out.setRGB(x, y, (grown[y * w + x] << 24) | rgb);
			}
		}

		TINTED.put(key, out);
		return out;
	}

	//	Làm dày nét: mỗi điểm lấy alpha lớn nhất trong hình tròn bán kính radius quanh nó
	private static int[] dilate(int[] alpha, int w, int h, int radius) {
		int[] out = new int[alpha.length];
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int best = 0;
				for (int dy = -radius; dy <= radius && best < 255; dy++) {
					int yy = y + dy;
					if (yy < 0 || yy >= h) {
						continue;
					}
					for (int dx = -radius; dx <= radius; dx++) {
						int xx = x + dx;
						if (xx >= 0 && xx < w && dx * dx + dy * dy <= radius * radius) {
							best = Math.max(best, alpha[yy * w + xx]);
						}
					}
				}
				out[y * w + x] = best;
			}
		}
		return out;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Loading																											*/

	private static synchronized BufferedImage load(String path) {
		if (CACHE.containsKey(path)) {
			return CACHE.get(path);
		}

		BufferedImage loaded = null;
		try (InputStream in = HexIcon.class.getResourceAsStream(ROOT + path)) {
			if (in != null) {
				loaded = ImageIO.read(in);
			}
		} catch (IOException ignored) {
			loaded = null;
		}

		CACHE.put(path, loaded);
		return loaded;
	}
}