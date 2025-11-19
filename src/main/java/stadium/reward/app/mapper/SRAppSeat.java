package stadium.reward.app.mapper;

public class SRAppSeat {
	private Integer seatId;
	private Integer standId;
	private boolean isReserved;
	private String seatNumber;
	
	public Integer getSeatId() {
		return seatId;
	}
	public void setSeatId(Integer seatId) {
		this.seatId = seatId;
	}
	public Integer getStandId() {
		return standId;
	}
	public void setStandId(Integer standId) {
		this.standId = standId;
	}
	public boolean isReserved() {
		return isReserved;
	}
	public void setReserved(boolean isReserved) {
		this.isReserved = isReserved;
	}
	public String getSeatNumber() {
		return seatNumber;
	}
	public void setSeatNumber(String seatNumber) {
		this.seatNumber = seatNumber;
	}
	
}
