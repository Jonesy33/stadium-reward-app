package stadium.reward.app.mapper;

import java.time.LocalDateTime;

public class SRAppFan {
	private Integer fanId;
	private String firstName;
	private String lastName;
	private String email;
	private String phoneNumber;
	private Integer occupationId;
	private Integer preferredStandId;
	private LocalDateTime reservationTime;
	
	public Integer getFanId() {
		return fanId;
	}
	public void setFanId(Integer fanId) {
		this.fanId = fanId;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public Integer getOccupationId() {
		return occupationId;
	}
	public void setOccupationId(Integer occupationId) {
		this.occupationId = occupationId;
	}	
	public Integer getPreferredStandId() {
		return preferredStandId;
	}
	public void setPreferredStandId(Integer preferredStandId) {
		this.preferredStandId = preferredStandId;
	}
	public LocalDateTime getReservationTime() {
		return reservationTime;
	}
	public void setReservationTime(LocalDateTime reservationTime) {
		this.reservationTime = reservationTime;
	}
		
}
