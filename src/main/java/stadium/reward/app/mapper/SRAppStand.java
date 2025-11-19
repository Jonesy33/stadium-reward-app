package stadium.reward.app.mapper;

import java.math.BigDecimal;

public class SRAppStand {
	private Integer standId;
	private String standPosition;
	private BigDecimal discountPrice;
	private Integer priorityRuleId;
	public Integer getStandId() {
		return standId;
	}
	public void setStandId(Integer standId) {
		this.standId = standId;
	}
	public String getStandPosition() {
		return standPosition;
	}
	public void setStandPosition(String standPosition) {
		this.standPosition = standPosition;
	}
	public BigDecimal getDiscountPrice() {
		return discountPrice;
	}
	public void setDiscountPrice(BigDecimal discountPrice) {
		this.discountPrice = discountPrice;
	}
	public Integer getPriorityRuleId() {
		return priorityRuleId;
	}
	public void setPriorityRuleId(Integer priorityRuleId) {
		this.priorityRuleId = priorityRuleId;
	}
	
}
