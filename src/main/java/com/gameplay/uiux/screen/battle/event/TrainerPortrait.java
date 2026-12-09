package com.gameplay.uiux.screen.battle.event;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//	Ảnh trainer toàn thân ở assets/trainer/<tên>.png, chỉ lấy nửa trên (đầu tới eo) để đặt trong khung giới thiệu chiêu. Có cache; không có file thì null
public final class TrainerPortrait {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final String FOLDER = "trainer/";
	private static final double UPPER_RATIO = 0.5;									//	Lấy bấy nhiêu chiều cao từ trên xuống
	private static final BufferedImage MISSING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
	private static final Map<String, BufferedImage> CACHE = new HashMap<>();

	private TrainerPortrait() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Load																											*/

	//	Thử lần lượt từng tên (không phân biệt hoa thường), trả ảnh nửa trên của tên đầu tiên có file; không tên nào có thì null
	public static BufferedImage upperHalf(List<String> keys) {
		for (String key : keys) {
			if (key == null || key.isBlank()) {
				continue;
			}

			BufferedImage image;
			synchronized (CACHE) {
				image = CACHE.computeIfAbsent(key.toLowerCase(), TrainerPortrait::load);
			}
			if (image != MISSING) {
				return image;
			}
		}
		return null;
	}

	private static BufferedImage load(String key) {
		String path = FOLDER + key + ".png";
		try (InputStream in = TrainerPortrait.class.getResourceAsStream("/assets/" + path)) {
			BufferedImage full = null;
			if (in != null) {
				full = ImageIO.read(in);
			} else {
				Path file = Path.of("resources", "assets", path);
				if (Files.exists(file)) {
					full = ImageIO.read(file.toFile());
				}
			}
			if (full == null) {
				return MISSING;
			}

			int height = Math.max(1, (int) Math.round(full.getHeight() * UPPER_RATIO));
			return full.getSubimage(0, 0, full.getWidth(), height);
		} catch (IOException e) {
			return MISSING;
		}
	}
}