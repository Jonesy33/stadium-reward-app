package stadium.reward.app.mapper;

import java.time.LocalDateTime;

public class SRAppRewardResult {
	private Integer rewardId;
	private Integer fanId;
	private Integer standId;
	private Integer seatId;
	private LocalDateTime rewardedAt;
	
	public Integer getRewardId() {
		return rewardId;
	}
	public void setRewardId(Integer rewardId) {
		this.rewardId = rewardId;
	}
	public Integer getFanId() {
		return fanId;
	}
	public void setFanId(Integer fanId) {
		this.fanId = fanId;
	}
	public Integer getStandId() {
		return standId;
	}
	public void setStandId(Integer standId) {
		this.standId = standId;
	}
	public Integer getSeatId() {
		return seatId;
	}
	public void setSeatId(Integer seatId) {
		this.seatId = seatId;
	}
	public LocalDateTime getRewardedAt() {
		return rewardedAt;
	}
	public void setRewardedAt(LocalDateTime rewardedAt) {
		this.rewardedAt = rewardedAt;
	}
	

}
