package com.gameplay.data.play;

import com.gameplay.data.masterdata.data.master.registry.unit.starpartner.StandbyStarPartnerRegistry;
import com.gameplay.data.masterdata.template.unit.type.playable.standby.StandbyStarPartner;
import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartnerCollection;
import com.gameplay.data.play.collection.teampreset.TeamPresetStorage;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class PlayProfile {

	private final UUID trainerId;
	private String profileName;
	private final Instant createTime;

	private final OwnedStarPartnerCollection ownedStarPartnerCollection;
	private final TeamPresetStorage teamPresetStorage;

	//	Dựng khung: dùng chung cho profile mới và profile khôi phục từ save
	private PlayProfile(UUID trainerId, String profileName, Instant createTime,
						OwnedStarPartnerCollection collection, TeamPresetStorage teamPresetStorage) {
		this.trainerId = trainerId;
		this.profileName = profileName;
		this.createTime = createTime;
		this.ownedStarPartnerCollection = collection;
		this.teamPresetStorage = teamPresetStorage;
	}

	//	Profile mới: tặng partner khởi đầu và cho vào đội
	public PlayProfile(UUID trainerId, String profileName, Instant createTime) {
		this(trainerId, profileName, createTime, new OwnedStarPartnerCollection(), new TeamPresetStorage());
		StandbyStarPartner starter = StandbyStarPartnerRegistry.getStarPartnerByCode("Ryuusei and Pikachu");
		ownedStarPartnerCollection.uniteStandbyStarPartner(starter);
		teamPresetStorage.getActiveTeamPreset().joinTeam(ownedStarPartnerCollection.getStarPartner(starter));
	}

	//	Profile từ file save: dữ liệu đã có đủ trong collection và storage, không tặng gì thêm
	public static PlayProfile restore(UUID trainerId, String profileName, Instant createTime,
									  OwnedStarPartnerCollection collection, TeamPresetStorage teamPresetStorage) {
		return new PlayProfile(trainerId, profileName, createTime, collection, teamPresetStorage);
	}

	public PlayProfile(String profileName) {
		this(UUID.randomUUID(), profileName, Instant.now());
	}

	public UUID getTrainerId() {
		return trainerId;
	}

	public Instant getCreateTime() {
		return createTime;
	}

	public String getCreateDate() {
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy").withZone(ZoneId.systemDefault());
		return dateTimeFormatter.format(createTime);
	}

	public String getCreateDateAndTime() {
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm dd-MM-yyyy").withZone(ZoneId.systemDefault());
		return dateTimeFormatter.format(createTime);
	}

	public String getProfileName() {
		return profileName;
	}

	public boolean changeProfileName(String newProfileName) {
		if (profileName.equals(newProfileName)) {
			return false;
		}

		this.profileName = newProfileName;

		return true;
	}

	public OwnedStarPartnerCollection getOwnedStarPartnerCollection() {
		return ownedStarPartnerCollection;
	}

	public TeamPresetStorage getTeamPresetStorage() {
		return teamPresetStorage;
	}
}
