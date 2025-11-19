package stadium.reward.app.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import stadium.reward.app.controller.Stand;

@Mapper
public interface SRAppRepository {
	
	@Insert("INSERT INTO fan (first_name, last_name, email, phone_number, occupation_id, preferred_stand_id, reservation_time) VALUES (#{firstName}, #{lastName}, #{email}, #{phoneNumber}, #{occupationId}, #{preferredStandId}, #{reservationTime})")
	public void saveFan(SRAppFan fan);
	
	@Delete("DELETE FROM fan")
	public void deleteAllFans();
	
	@Select("SELECT * FROM fan")
	@Results(id="FanDataResult", value= {
			@Result(column="fan_id", property="fanId"),
			@Result(column="first_name", property="firstName"),
			@Result(column="last_name", property="lastName"),
			@Result(column="email", property="email"),
			@Result(column="phone_number", property="phoneNumber"),
			@Result(column="occupation_id", property="occupationId"),
			@Result(column="preferred_stand_id", property="preferredStandId"),
			@Result(column="reservation_time", property="reservationTime")}
	)
	public List<SRAppFan> findFans();
	
	@Select("SELECT * FROM occupation")
	@Results(id="OccupationDataResults", value= {
			@Result(column="occupation_id", property="occupationId"),
			@Result(column="full_name", property="fullName"),
			@Result(column="abbreviation", property="abbreviation")}
	)
	public List<SRAppOccupation> findOccupations();
	
	@Insert("INSERT INTO occupation (full_name) VALUES (#{fullName})")
	@Options(useGeneratedKeys=true, keyProperty="occupationId", keyColumn="occupation_id")
	public void saveOccupation(SRAppOccupation occupation);
	
	@Select("SELECT * FROM occupation WHERE occupation_id = #{occupation_id}")
	@Results(id="OccupationDataResult", value= {
			@Result(column="occupation_id", property="occupationId"),
			@Result(column="full_name", property="fullName"),
			@Result(column="abbreviation", property="abbreviation")}
	)
	public SRAppOccupation findOccupationById(Integer occupation_id);
	
	@Select("SELECT * FROM priority_rule")
	@Results(id="PriorityRuleDataResults", value= {
			@Result(column="priority_rule_id", property="priorityRuleId"),
			@Result(column="rule_name", property="ruleName"),
			@Result(column="rule_formula", property="ruleFormula")}
	)
	public List<SRAppPriorityRule> findPriorityRules();

    // insert a reward result row
    @Insert("INSERT INTO reward_result (fan_id, stand_id, seat_id, rewarded_at) VALUES (#{fanId}, #{standId}, #{seatId}, #{rewardedAt})")
    @Options(useGeneratedKeys=true, keyProperty="rewardId", keyColumn="reward_id")
    public void saveRewardResult(SRAppRewardResult rr);
	
	@Select("SELECT * FROM reward_result")
	@Results(id="RewardResultDataResults", value= {
			@Result(column="reward_id", property="rewardId"),
			@Result(column="fan_id", property="fanId"),
			@Result(column="stand_id", property="standId"),
			@Result(column="seat_id", property="seatId"),
			@Result(column="rewarded_at", property="rewardedAt")}
	)
	public List<SRAppRewardResult> findRewardResults();
	
	@Select("SELECT * FROM seat")
	@Results(id="SeatDataResults", value= {
			@Result(column="seat_id", property="seatId"),
			@Result(column="stand_id", property="standId"),
			@Result(column="is_reserved", property="isReserved"),
			@Result(column="seat_number", property="seatNumber")}
	)
	public List<SRAppSeat> findSeats();
	
	@Select("SELECT * FROM stand")
	@Results(id="StandDataResults", value= {
			@Result(column="stand_id", property="standId"),
			@Result(column="stand_position", property="standPosition"),
			@Result(column="discount_price", property="discountPrice"),
			@Result(column="priority_rule_id", property="priorityRuleId")}
	)
	public List<SRAppStand> findStands();
	
	@Select("SELECT * FROM stand WHERE stand_id = #{stand_id}")
	@Results(id="StandDataResult", value= {
			@Result(column="stand_id", property="standId"),
			@Result(column="stand_position", property="standPosition"),
			@Result(column="discount_price", property="discountPrice"),
			@Result(column="priority_rule_id", property="priorityRuleId")}
	)
	public SRAppStand findStandById(Integer stand_id);
	
	//@Insert("INSERT INTO stand (stand_id, stand_position, discount_price) VALUES (#{standId}, #{standPosition}, #{discountPrice})")
	//public void saveStand(SRAppStand stand);
		
}
