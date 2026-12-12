package com.gameplay.uiux.widget.hex;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class HexIcon {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private static final String ROOT = "/assets/";

	private static final Map<String, BufferedImage> CACHE = new HashMap<>();	//	null = đã thử nạp mà không có ảnh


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