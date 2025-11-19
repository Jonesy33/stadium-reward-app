package stadium.reward.app.controller;

import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.*;


import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import stadium.reward.app.mapper.FPService;
import stadium.reward.app.mapper.FanPreferenceDTO;
import stadium.reward.app.mapper.FanPreferenceView;
import stadium.reward.app.mapper.SRAppFan;
import stadium.reward.app.mapper.SRAppOccupation;
import stadium.reward.app.mapper.SRAppPriorityRule;
import stadium.reward.app.mapper.SRAppRepository;
import stadium.reward.app.mapper.SRAppRewardResult;
import stadium.reward.app.mapper.SRAppSeat;
import stadium.reward.app.mapper.SRAppStand; 

@Controller
public class StadiumRewardAppController {
		
	@Autowired
	private SRAppRepository repository;
	
	@Autowired
	private FPService service;

	@GetMapping("/")
	public String home(Model model) {
			return "home-form";
	}
	
	@GetMapping("/preference")
	public String bootstrapPreferenceSummary(Model model) throws IOException, ParseException{
		List<Stand> stands = StadiumJsonReader.main();
		model.addAttribute("stands", stands);
		return "bootstrap-preference-summary-form";
	}
	
	@GetMapping("/gather-fan-preference")
	public String fanPreference(Model model) throws IOException, ParseException{

		List<SRAppFan> appFan = repository.findFans();
		List<SRAppOccupation> appOccupation = repository.findOccupations();
		List<SRAppPriorityRule> appPriorityRule = repository.findPriorityRules();
		List<SRAppRewardResult> appRewardResult = repository.findRewardResults();
		List<SRAppSeat> appSeat = repository.findSeats();
		List<SRAppStand> appStand = repository.findStands();
		
		model.addAttribute("SRAppFan", appFan);
		model.addAttribute("SRAppOccupation", appOccupation);
		model.addAttribute("SRAppPriorityRule", appPriorityRule);
		model.addAttribute("SRAppRewardResult", appRewardResult);
		model.addAttribute("SRAppSeat", appSeat);
		model.addAttribute("SRAppStand", appStand);
		
		return "fan-preference-form";
	}
	
	@GetMapping("/fan-preference")
	public String gatherFanPreference(Model model) throws IOException, ParseException{
		
		List<FanPreferenceView> rows = service.findFanPreferenceViews();
		
		model.addAttribute("rows", rows);
		
		return "gather-fan-preference-form";
	}
	
	//for the import button
    @PostMapping("/fan-preference")
    public ResponseEntity importBatch(
            @RequestBody 
            List<FanPreferenceDTO> rows) {
    	
        service.insertManyFanPreference(rows, true);
        
        return ResponseEntity.ok().build();
    }
    
    //for the add button
    @PostMapping("/fan")
    public ResponseEntity<Map<String,Object>> addOne(@RequestBody FanPreferenceDTO dto) {
        int saved = service.appendOneFanPreference(dto); // no delete here
        return ResponseEntity.ok(Map.of("savedCount", saved));
    }  
    
    //for the import and append button
    @PutMapping("/fan-preference")
    public ResponseEntity importAppendBatch(
            @RequestBody 
            List<FanPreferenceDTO> rows) {
    	
        service.insertManyFanPreference(rows, false);
        
        return ResponseEntity.ok().build();
    }
}
