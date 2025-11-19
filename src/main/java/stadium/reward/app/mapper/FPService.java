package stadium.reward.app.mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FPService {

    @Autowired
    private SRAppRepository repository;

    private static final Logger logger = Logger.getLogger("FPService");

    
    public List<FanPreferenceView> findFanPreferenceViews() {

        List<FanPreferenceView> rows = new ArrayList<>();

        List<SRAppFan> fans = repository.findFans();
        List<SRAppOccupation> occupations = repository.findOccupations();
        List<SRAppStand> stands = repository.findStands();

        Map<Integer, String> occupationMap = new HashMap<>();
        for (SRAppOccupation occupation : occupations) {
            occupationMap.put(occupation.getOccupationId(), occupation.getFullName());
        }

        Map<Integer, String> standMap = new HashMap<>();
        for (SRAppStand stand : stands) {
            standMap.put(stand.getStandId(), stand.getStandPosition());
        }

        for (SRAppFan fan : fans) {
            FanPreferenceView row = new FanPreferenceView();

            row.setFirstName(fan.getFirstName());
            row.setLastName(fan.getLastName());
            row.setEmail(fan.getEmail());
            row.setPhone(fan.getPhoneNumber());
            row.setFirstOccupation(occupationMap.get(fan.getOccupationId()));
            row.setPreferredStand(standMap.get(fan.getPreferredStandId()));
            row.setReservationTime(fan.getReservationTime().toString());

            rows.add(row);
        }

        return rows;
    }

    //import btn
    public void insertManyFanPreference(List<FanPreferenceDTO> rows, boolean deleteExisting) {

        List<SRAppOccupation> occupations = repository.findOccupations();
        List<SRAppStand> stands = repository.findStands();

        Map<String, Integer> occupationMap = new HashMap<>();
        for (SRAppOccupation occupation : occupations) {
            occupationMap.put(norm(occupation.getFullName()), occupation.getOccupationId());
        }

        Map<String, Integer> standMap = new HashMap<>();
        for (SRAppStand stand : stands) {
            standMap.put(norm(stand.getStandPosition()), stand.getStandId());
            logger.log(Level.FINE, "Stand pos={0} id={1}",
                    new Object[]{stand.getStandPosition(), String.valueOf(stand.getStandId())});
        }

        if (deleteExisting) {
        	repository.deleteAllFans();
        }

        for (FanPreferenceDTO fanPref : rows) {
            SRAppFan row = mapDtoToFan(fanPref, occupationMap, standMap);
            repository.saveFan(row);
        }
    }

    // for Add button
    public int appendOneFanPreference(FanPreferenceDTO dto) {
        if (dto == null) return 0;

        List<SRAppOccupation> occupations = repository.findOccupations();
        List<SRAppStand> stands = repository.findStands();

        Map<String, Integer> occIdByName = new HashMap<>();
        for (SRAppOccupation o : occupations) occIdByName.put(norm(o.getFullName()), o.getOccupationId());

        Map<String, Integer> standIdByPos = new HashMap<>();
        for (SRAppStand s : stands) standIdByPos.put(norm(s.getStandPosition()), s.getStandId());

        SRAppFan fan = mapDtoToFan(dto, occIdByName, standIdByPos);
        repository.saveFan(fan); // single fan insert without clearing
        return 1;
    }

    //make everything lower case 
    private static String norm(String s) { return s.toLowerCase(); }

    private static LocalDateTime parseReservation(String raw) {
		DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
		LocalDateTime reservationTime = LocalDateTime.parse(raw, timeFormat);
        return reservationTime;
    }

    //Map a FanPreferenceDTO to SRAppFan
    private SRAppFan mapDtoToFan(
            FanPreferenceDTO d,
            Map<String, Integer> occIdByName,
            Map<String, Integer> standIdByPos) {

        // Resolve occupation 
        String occKey = norm(d.getFirstOccupation());
        Integer occupationId = occIdByName.get(occKey);
        if (occupationId == null) {
            SRAppOccupation occ = new SRAppOccupation();
            occ.setFullName(d.getFirstOccupation().trim());
            repository.saveOccupation(occ);           
            occupationId = occ.getOccupationId();
            occIdByName.put(norm(occ.getFullName()), occupationId);
        }
      
        // Resolve stand 
        String standKey = norm(d.getPreferredStand());
        Integer preferredStandId = standIdByPos.get(standKey);
        
        LocalDateTime reservationTime = parseReservation(d.getReservationTime());

        SRAppFan fan = new SRAppFan();
        fan.setFirstName(d.getFirstName());
        fan.setLastName(d.getLastName());
        fan.setEmail(d.getEmail());
        fan.setPhoneNumber(d.getPhone());        // screwed up naming for phone 
        fan.setOccupationId(occupationId);
        fan.setPreferredStandId(preferredStandId);
        fan.setReservationTime(reservationTime);
        return fan;
    }

}
