package com.gameplay.uiux.screen.battle.menu;

import com.gameplay.uiux.widget.button.Button;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

//	Menu nhỏ nổi lên trên màn đấu (không thay màn chính): nút "Menu" ở góc trên trái, bấm thì hiện bảng gồm các thanh âm lượng,
//	Tiếp tục và Bỏ chạy. Bấm ra ngoài hoặc Esc để đóng. Không giữ trạng thái trận
public class BattleMenu {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int MARGIN = 16;
	private static final int BUTTON_WIDTH = 88;
	private static final int BUTTON_HEIGHT = 34;

	private static final int PANEL_WIDTH = 300;
	private static final int PADDING = 16;
	private static final int ROW_HEIGHT = 46;
	private static final int STEP_BOX = 22;								//	Ô - / + hai đầu thanh âm lượng
	private static final float KEY_STEP = 0.05f;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Runnable onFlee;
	private final List<VolumeControl> volumes;
	private final Runnable onChanged;										//	Báo màn hình vẽ lại

	private volatile boolean open;
	private int focus = 0;												//	Thanh âm lượng đang chọn bằng bàn phím

	private final Rectangle buttonBounds = new Rectangle(MARGIN, MARGIN, BUTTON_WIDTH, BUTTON_HEIGHT);
	private Rectangle panelBounds = new Rectangle();

	private record SliderHit(Rectangle track, Rectangle minus, Rectangle plus, VolumeControl control) {
	}

	private List<SliderHit> sliders = List.of();							//	Vùng bấm của lần vẽ gần nhất
	private List<Button> buttons = List.of();

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public BattleMenu(Runnable onFlee, List<VolumeControl> volumes, Runnable onChanged) {
		this.onFlee = onFlee;
		this.volumes = (volumes == null) ? List.of() : List.copyOf(volumes);
		this.onChanged = (onChanged == null) ? () -> { } : onChanged;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	State																											*/

	public boolean isOpen() {
		return open;
	}

	public void open() {
		open = true;
		onChanged.run();
	}

	public void close() {
		open = false;
		onChanged.run();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, int width, int height) {
		if (open) {
			g.setColor(new Color(0, 0, 0, 90));										//	Làm tối nhẹ màn chính phía sau, vẫn nhìn thấy
			g.fillRect(0, 0, width, height);
		}

		new Button("Menu", this::open).setBounds(buttonBounds.x, buttonBounds.y, buttonBounds.width, buttonBounds.height).paint(g);

		if (!open) {
			sliders = List.of();
			buttons = List.of();
			return;
		}

		int rows = volumes.size();
		int panelHeight = PADDING + 28 + rows * ROW_HEIGHT + 44 + PADDING;
		panelBounds = new Rectangle(MARGIN, buttonBounds.y + buttonBounds.height + 8, PANEL_WIDTH, panelHeight);

		g.setColor(new Color(12, 16, 40, 240));
		g.fillRoundRect(panelBounds.x, panelBounds.y, panelBounds.width, panelBounds.height, 16, 16);
		g.setColor(new Color(120, 200, 255, 200));
		g.drawRoundRect(panelBounds.x, panelBounds.y, panelBounds.width, panelBounds.height, 16, 16);

		int x = panelBounds.x + PADDING;
		int innerWidth = PANEL_WIDTH - 2 * PADDING;
		int y = panelBounds.y + PADDING;

		g.setFont(g.getFont().deriveFont(Font.BOLD, 18f));
		g.setColor(Color.WHITE);
		g.drawString("Menu", x, y + 18);
		y += 28;

		List<SliderHit> hits = new ArrayList<>();
		focus = Math.max(0, Math.min(focus, Math.max(0, rows - 1)));
		for (int i = 0; i < rows; i++) {
			hits.add(paintSlider(g, volumes.get(i), x, y, innerWidth, i == focus));
			y += ROW_HEIGHT;
		}
		sliders = hits;

		int buttonWidth = (innerWidth - 10) / 2;
		List<Button> next = new ArrayList<>();
		Button resume = new Button("Tiếp tục", this::close).setBounds(x, y, buttonWidth, 40);
		Button flee = new Button("Bỏ chạy", () -> {
			close();
			onFlee.run();
		}).setBounds(x + buttonWidth + 10, y, buttonWidth, 40);
		resume.paint(g);
		flee.paint(g);
		next.add(resume);
		next.add(flee);
		buttons = next;
	}

	//	Một hàng: tên + phần trăm, rồi [-] thanh [+]
	private SliderHit paintSlider(Graphics2D g, VolumeControl control, int x, int y, int width, boolean focused) {
		float value = clamp(control.get());

		g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
		g.setColor(Color.WHITE);
		g.drawString(control.label(), x, y + 12);
		String percent = Math.round(value * 100) + "%";
		g.drawString(percent, x + width - g.getFontMetrics().stringWidth(percent), y + 12);

		int barY = y + 20;
		Rectangle minus = new Rectangle(x, barY, STEP_BOX, STEP_BOX);
		Rectangle plus = new Rectangle(x + width - STEP_BOX, barY, STEP_BOX, STEP_BOX);
		Rectangle track = new Rectangle(x + STEP_BOX + 10, barY + STEP_BOX / 2 - 5, width - 2 * STEP_BOX - 20, 10);

		paintStepBox(g, minus, "-");
		paintStepBox(g, plus, "+");

		g.setColor(new Color(255, 255, 255, 50));
		g.fillRoundRect(track.x, track.y, track.width, track.height, 10, 10);
		g.setColor(new Color(90, 210, 120));
		g.fillRoundRect(track.x, track.y, Math.round(track.width * value), track.height, 10, 10);

		int knobX = track.x + Math.round(track.width * value);
		g.setColor(Color.WHITE);
		g.fillOval(knobX - 8, track.y + track.height / 2 - 8, 16, 16);

		if (focused) {
			g.setStroke(new BasicStroke(2f));
			g.setColor(Color.YELLOW);
			g.drawRoundRect(x - 6, y - 4, width + 12, ROW_HEIGHT - 6, 10, 10);
			g.setStroke(new BasicStroke(1f));
		}
		return new SliderHit(new Rectangle(track.x - 6, track.y - 8, track.width + 12, track.height + 16), minus, plus, control);
	}

	private static void paintStepBox(Graphics2D g, Rectangle box, String label) {
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRoundRect(box.x, box.y, box.width, box.height, 6, 6);
		g.setFont(g.getFont().deriveFont(Font.BOLD, 15f));
		g.setColor(Color.WHITE);
		g.drawString(label, box.x + (box.width - g.getFontMetrics().stringWidth(label)) / 2, box.y + box.height - 6);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	//	true nếu menu đã xử lý cú bấm (màn chính không xử lý nữa). Đang mở thì mọi cú bấm đều thuộc menu: ngoài bảng = đóng
	public boolean onClick(int x, int y) {
		if (buttonBounds.contains(x, y)) {
			if (open) {
				close();
			} else {
				open();
			}
			return true;
		}
		if (!open) {
			return false;
		}

		for (int i = 0; i < sliders.size(); i++) {
			SliderHit hit = sliders.get(i);
			if (hit.minus().contains(x, y)) {
				focus = i;
				change(hit.control(), -KEY_STEP);
				return true;
			}
			if (hit.plus().contains(x, y)) {
				focus = i;
				change(hit.control(), KEY_STEP);
				return true;
			}
			if (hit.track().contains(x, y)) {
				focus = i;
				set(hit.control(), (x - (hit.track().x + 6)) / (float) (hit.track().width - 12));
				return true;
			}
		}

		for (Button button : buttons) {
			if (button.click(x, y)) {
				return true;
			}
		}

		if (!panelBounds.contains(x, y)) {
			close();
		}
		return true;
	}

	//	Phím khi menu đang mở: Esc đóng, ↑/↓ chọn thanh âm lượng, ←/→ chỉnh
	public boolean onKey(KeyEvent event) {
		if (!open) {
			return false;
		}

		int key = event.getKeyCode();
		if (key == KeyEvent.VK_ESCAPE) {
			close();
		} else if (key == KeyEvent.VK_UP) {
			focus = Math.max(0, focus - 1);
			onChanged.run();
		} else if (key == KeyEvent.VK_DOWN) {
			focus = Math.min(Math.max(0, volumes.size() - 1), focus + 1);
			onChanged.run();
		} else if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT) && !volumes.isEmpty()) {
			change(volumes.get(focus), key == KeyEvent.VK_LEFT ? -KEY_STEP : KEY_STEP);
		}
		return true;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Volume																											*/

	private void change(VolumeControl control, float delta) {
		set(control, control.get() + delta);
	}

	private void set(VolumeControl control, float value) {
		control.set(clamp(value));
		onChanged.run();
	}

	private static float clamp(float value) {
		return Math.max(0f, Math.min(1f, value));
	}
}