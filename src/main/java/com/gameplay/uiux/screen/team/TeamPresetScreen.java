package com.gameplay.uiux.screen.team;

import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartner;
import com.gameplay.data.play.collection.teampreset.TeamPreset;
import com.gameplay.data.play.collection.teampreset.TeamPresetStorage;
import com.gameplay.uiux.core.Screen;
import com.gameplay.uiux.core.ScreenManager;
import com.gameplay.uiux.widget.button.Button;
import com.gameplay.uiux.widget.collection.team.GlassPainter;
import com.gameplay.uiux.widget.font.ScreenFonts;

import javax.swing.JOptionPane;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//	Màn Team Preset: 3 slot của đội đang chọn + collection thu nhỏ bên dưới; danh sách đội nằm trong hộp thoại "Teams"
public class TeamPresetScreen implements Screen {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int MARGIN = 60;
	private static final int HEADER_TOP = 24;
	private static final int RIBBON_H = 48;
	private static final int PANEL_TOP = 100;
	private static final int SLOT_PANEL_H = 270;
	private static final int PANEL_GAP = 16;
	private static final int PANEL_PAD = 24;
	private static final int BOTTOM_BAR_H = 84;
	private static final int CONTROL_H = 48;
	private static final int ACTION_H = 40;

	private enum Area {
		SLOTS, PICKER
	}

	private record Control(Rectangle bounds, Runnable action) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final ScreenManager screens;
	private final TeamPresetStorage storage;
	private final Supplier<List<OwnedStarPartner<?>>> ownedPartners;
	private final Runnable onChanged;										//	Gọi sau mỗi thay đổi (để lưu)
	private final Runnable onBack;

	private final TeamSlotsPanel slotsPanel;
	private final PartnerPickerPanel pickerPanel;
	private final TeamListDialog teamDialog;

	private final Button backButton;
	private final Button shiftLeftButton = new Button("<", this::shiftLeft).setFont(ScreenFonts.BUTTON);
	private final Button shiftRightButton = new Button(">", this::shiftRight).setFont(ScreenFonts.BUTTON);
	private final Button removeButton = new Button("Remove", this::removeSelected).setFont(ScreenFonts.BUTTON);

	private List<OwnedStarPartner<?>> owned = List.of();					//	Kho gốc
	private List<OwnedStarPartner<?>> display = List.of();					//	Kho đã xếp: thành viên đội hiện tại ở đầu, theo thứ tự slot
	private Area area = Area.SLOTS;
	private int selectedSlot = 1;											//	1..3
	private int pickerFocus = 0;											//	0-based trong display
	private List<Control> controls = List.of();

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public TeamPresetScreen(ScreenManager screens, TeamPresetStorage storage,
							Supplier<List<OwnedStarPartner<?>>> ownedPartners, Runnable onChanged, Runnable onBack) {
		this.screens = screens;
		this.storage = storage;
		this.ownedPartners = ownedPartners;
		this.onChanged = onChanged;
		this.onBack = onBack;

		this.slotsPanel = new TeamSlotsPanel();
		this.pickerPanel = new PartnerPickerPanel();
		this.teamDialog = new TeamListDialog(this::selectPreset);
		this.backButton = new Button("Return", onBack).setFont(ScreenFonts.BUTTON);

		reload();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Lifecycle																										*/

	@Override
	public void onEnter() {
		reload();
	}

	@Override
	public void onExit() {
	}

	private void reload() {
		this.owned = new ArrayList<>(ownedPartners.get());
		resetSelectedSlot();
		rebuildDisplay();
		pickerPanel.resetScroll();
	}

	//	Thành viên đội hiện tại lên đầu (theo thứ tự slot), phần còn lại giữ thứ tự gốc; ô đang chọn đi theo partner của nó
	private void rebuildDisplay() {
		OwnedStarPartner<?> focused = (pickerFocus >= 0 && pickerFocus < display.size()) ? display.get(pickerFocus) : null;

		List<OwnedStarPartner<?>> next = new ArrayList<>(storage.getActiveTeamPreset().getStarPartners());
		for (OwnedStarPartner<?> partner : owned) {
			if (!next.contains(partner)) {
				next.add(partner);
			}
		}
		this.display = next;

		int index = (focused == null) ? 0 : next.indexOf(focused);
		this.pickerFocus = next.isEmpty() ? 0 : Math.max(0, index);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public void paint(Graphics2D g, int width, int height) {
		GlassPainter.background(g, width, height);
		TeamPreset preset = storage.getActiveTeamPreset();

		//	1. Đầu trang: băng "Team Preset" + băng tên đội hiện tại
		GlassPainter.ribbon(g, MARGIN + 250, HEADER_TOP, 320, RIBBON_H, GlassPainter.PURPLE_TOP, GlassPainter.PURPLE_BOTTOM);
		GlassPainter.labelFit(g, ScreenFonts.TITLE, preset.getTeamName(), MARGIN + 425, HEADER_TOP + RIBBON_H / 2 + 8, 24f, 230);
		GlassPainter.ribbon(g, MARGIN, HEADER_TOP, 280, RIBBON_H, GlassPainter.BLUE_TOP, GlassPainter.BLUE_BOTTOM);
		GlassPainter.label(g, ScreenFonts.TITLE, "Team Preset", MARGIN + 140, HEADER_TOP + RIBBON_H / 2 + 8, 24f);

		//	2. Khung ba slot + nút thao tác slot đang chọn
		int panelW = width - 2 * MARGIN;
		GlassPainter.panel(g, MARGIN, PANEL_TOP, panelW, SLOT_PANEL_H);
		slotsPanel.paint(g, preset, selectedSlot, area == Area.SLOTS, width / 2, PANEL_TOP + PANEL_PAD);
		paintSlotActions(g, preset, width);

		//	3. Collection thu nhỏ bên dưới
		int pickerY = PANEL_TOP + SLOT_PANEL_H + PANEL_GAP;
		int pickerH = Math.max(120, height - BOTTOM_BAR_H - pickerY);
		pickerPanel.paint(g, display, partner -> preset.getStarPartners().contains(partner), pickerFocus, area == Area.PICKER,
				MARGIN, pickerY, panelW, pickerH);

		//	4. Hàng nút phía dưới: Return | Teams | New | Delete | Rename
		int barY = height - BOTTOM_BAR_H + (BOTTOM_BAR_H - CONTROL_H) / 2;
		backButton.setBounds(MARGIN, barY, 130, CONTROL_H).paint(g);
		paintControls(g, barY);

		//	5. Hộp thoại danh sách đội nằm trên cùng
		if (teamDialog.isOpen()) {
			teamDialog.paint(g, storage, width, height);
		}
	}

	private void paintSlotActions(Graphics2D g, TeamPreset preset, int width) {
		int y = PANEL_TOP + PANEL_PAD + TeamSlotsPanel.SLOT_HEIGHT + 16;
		int total = 56 + 10 + 56 + 10 + 150;
		int x = (width - total) / 2;
		boolean occupied = selectedSlot <= preset.getTeammateNumber();

		shiftLeftButton.setBounds(x, y, 56, ACTION_H).setEnabled(occupied && selectedSlot > 1).paint(g);
		shiftRightButton.setBounds(x + 66, y, 56, ACTION_H).setEnabled(occupied && selectedSlot < preset.getTeammateNumber()).paint(g);
		removeButton.setBounds(x + 132, y, 150, ACTION_H).setEnabled(occupied).paint(g);
	}

	private void paintControls(Graphics2D g, int barY) {
		List<Control> next = new ArrayList<>();
		int x = MARGIN + 160;

		x = control(g, next, x, barY, 200, "Teams (" + storage.getTeamPresetList().size() + ")", false, this::openTeams);
		x = control(g, next, x, barY, 150, "New", false, this::createPreset);
		x = control(g, next, x, barY, 150, "Delete", true, this::deletePreset);
		control(g, next, x, barY, 170, "Rename", false, this::renamePreset);
		controls = next;
	}

	//	Vẽ một ô băng; trả về x của ô kế tiếp
	private int control(Graphics2D g, List<Control> out, int x, int y, int w, String label, boolean danger, Runnable action) {
		GlassPainter.ribbon(g, x, y, w, CONTROL_H,
				danger ? GlassPainter.RED_TOP : GlassPainter.BLUE_TOP, danger ? GlassPainter.RED_BOTTOM : GlassPainter.BLUE_BOTTOM);
		GlassPainter.label(g, ScreenFonts.BUTTON, label, x + w / 2, y + CONTROL_H / 2 + 7, 22f);
		out.add(new Control(new Rectangle(x, y, w, CONTROL_H), action));
		return x + w + 14;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Actions																											*/

	private void changed() {
		rebuildDisplay();
		onChanged.run();
		screens.requestRepaint();
	}

	//	Slot mặc định: ô trống đầu tiên, đội đầy thì slot 1
	private void resetSelectedSlot() {
		TeamPreset preset = storage.getActiveTeamPreset();
		selectedSlot = preset.isFullTeam() ? 1 : preset.getTeammateNumber() + 1;
	}

	private int activeId() {
		return storage.getTeamPresetList().indexOf(storage.getActiveTeamPreset()) + 1;
	}

	private void openTeams() {
		teamDialog.open(activeId());
	}

	private void selectPreset(int id) {
		storage.setActiveTeamPreset(id);
		resetSelectedSlot();
		rebuildDisplay();
		pickerPanel.resetScroll();
		screens.requestRepaint();
	}

	//	Sang đội kế / trước (không vòng lại ở hai đầu)
	private void stepPreset(int step) {
		int id = activeId() + step;
		if (id >= 1 && id <= storage.getTeamPresetList().size()) {
			selectPreset(id);
		}
	}

	private void createPreset() {
		storage.createNewTeamPreset();
		resetSelectedSlot();
		pickerPanel.resetScroll();
		changed();
	}

	private void deletePreset() {
		int choice = JOptionPane.showConfirmDialog(null, "Delete \"" + storage.getActiveTeamPreset().getTeamName() + "\"?",
				"Delete team", JOptionPane.YES_NO_OPTION);
		if (choice != JOptionPane.YES_OPTION) {
			return;
		}

		storage.removeTeamPreset(activeId());
		resetSelectedSlot();
		pickerPanel.resetScroll();
		changed();
	}

	private void renamePreset() {
		TeamPreset preset = storage.getActiveTeamPreset();
		String input = JOptionPane.showInputDialog(null, "Team name:", preset.getTeamName());
		if (input == null || input.isBlank()) {
			return;
		}

		if (!preset.isValidName(input.trim())) {
			JOptionPane.showMessageDialog(null, "Name is too long.", "Rename team", JOptionPane.WARNING_MESSAGE);
			return;
		}

		preset.changeName(input.trim());
		changed();
	}

	private void removeSelected() {
		TeamPreset preset = storage.getActiveTeamPreset();
		if (selectedSlot > preset.getTeammateNumber()) {
			return;
		}

		preset.leaveTeam(selectedSlot);
		selectedSlot = Math.min(selectedSlot, Math.min(TeamSlotsPanel.SLOT_COUNT, preset.getTeammateNumber() + 1));
		changed();
	}

	private void shiftLeft() {
		shiftSelected(-1);
	}

	private void shiftRight() {
		shiftSelected(1);
	}

	private void shiftSelected(int delta) {
		TeamPreset preset = storage.getActiveTeamPreset();
		int target = selectedSlot + delta;
		if (selectedSlot > preset.getTeammateNumber() || target < 1 || target > preset.getTeammateNumber()) {
			return;
		}

		preset.swap(selectedSlot, target);
		selectedSlot = target;
		changed();
	}

	//	Slot đang chọn có người thì thay bằng partner này, trống thì thêm vào cuối đội
	private void pick(int index) {
		if (index < 0 || index >= display.size()) {
			return;
		}

		TeamPreset preset = storage.getActiveTeamPreset();
		OwnedStarPartner<?> partner = display.get(index);
		if (preset.getStarPartners().contains(partner)) {
			return;
		}

		if (selectedSlot <= preset.getTeammateNumber()) {
			preset.swapFromStorage(partner, selectedSlot);
		} else {
			preset.joinTeam(partner);
			selectedSlot = Math.min(TeamSlotsPanel.SLOT_COUNT, preset.getTeammateNumber() + 1);
		}

		pickerFocus = index;
		changed();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	@Override
	public void onClick(int x, int y) {
		if (teamDialog.isOpen()) {											//	Hộp thoại đang mở: chỉ nhận cú bấm trong hộp thoại
			teamDialog.click(x, y);
			screens.requestRepaint();
			return;
		}

		if (backButton.click(x, y) || shiftLeftButton.click(x, y) || shiftRightButton.click(x, y) || removeButton.click(x, y)) {
			screens.requestRepaint();
			return;
		}
		for (Control control : controls) {
			if (control.bounds().contains(x, y)) {
				control.action().run();
				screens.requestRepaint();
				return;
			}
		}

		if (pickerPanel.clickTrack(x, y)) {
			screens.requestRepaint();
			return;
		}

		int slot = slotsPanel.slotAt(x, y);
		if (slot > 0) {
			area = Area.SLOTS;
			selectedSlot = slot;
			screens.requestRepaint();
			return;
		}

		int index = pickerPanel.indexAt(x, y);
		if (index >= 0) {
			area = Area.PICKER;
			pickerFocus = index;
			pick(index);
		}
	}

	@Override
	public void onMouseMove(int x, int y) {
		if (teamDialog.isOpen()) {
			teamDialog.mouseMoved(x, y);
			screens.requestRepaint();
			return;
		}

		backButton.mouseMoved(x, y);
		shiftLeftButton.mouseMoved(x, y);
		shiftRightButton.mouseMoved(x, y);
		removeButton.mouseMoved(x, y);

		int index = pickerPanel.indexAt(x, y);
		if (index >= 0 && index != pickerFocus) {
			pickerFocus = index;
		}
		screens.requestRepaint();
	}

	//	Gọi từ chỗ nhận sự kiện lăn chuột (MouseWheelEvent.getWheelRotation()): dương = cuộn xuống
	public void onWheel(int rotation) {
		if (teamDialog.isOpen()) {
			teamDialog.wheel(rotation);
		} else {
			pickerPanel.wheel(rotation);
		}
		screens.requestRepaint();
	}

	@Override
	public void onKey(KeyEvent event) {
		if (event.getID() != KeyEvent.KEY_PRESSED) {
			return;
		}
		int key = event.getKeyCode();

		if (teamDialog.isOpen()) {
			teamDialog.key(key, storage.getTeamPresetList().size());
			screens.requestRepaint();
			return;
		}

		switch (key) {
			case KeyEvent.VK_ESCAPE -> onBack.run();
			case KeyEvent.VK_TAB -> area = (area == Area.SLOTS) ? Area.PICKER : Area.SLOTS;
			case KeyEvent.VK_T -> openTeams();
			case KeyEvent.VK_N -> createPreset();
			case KeyEvent.VK_F2 -> renamePreset();
			case KeyEvent.VK_DELETE, KeyEvent.VK_BACK_SPACE -> removeSelected();
			case KeyEvent.VK_OPEN_BRACKET -> shiftSelected(-1);
			case KeyEvent.VK_CLOSE_BRACKET -> shiftSelected(1);
			case KeyEvent.VK_LEFT -> moveHorizontal(-1);
			case KeyEvent.VK_RIGHT -> moveHorizontal(1);
			case KeyEvent.VK_UP -> moveVertical(-1);
			case KeyEvent.VK_DOWN -> moveVertical(1);
			case KeyEvent.VK_ENTER -> {
				if (area == Area.PICKER) {
					pick(pickerFocus);
				} else {
					area = Area.PICKER;										//	Slot đã chọn: sang kho để chọn partner
				}
			}
			default -> {
			}
		}
		screens.requestRepaint();
	}

	private void moveHorizontal(int step) {
		if (area == Area.SLOTS) {
			selectedSlot = Math.max(1, Math.min(TeamSlotsPanel.SLOT_COUNT, selectedSlot + step));
		} else if (!display.isEmpty()) {
			pickerFocus = Math.max(0, Math.min(display.size() - 1, pickerFocus + step));
		}
	}

	//	Ở vùng slot: ↑/↓ đổi đội; ở vùng kho: nhảy một hàng
	private void moveVertical(int step) {
		if (area == Area.SLOTS) {
			stepPreset(step);
		} else if (!display.isEmpty()) {
			pickerFocus = Math.max(0, Math.min(display.size() - 1, pickerFocus + step * pickerPanel.getColumns()));
		}
	}
}
