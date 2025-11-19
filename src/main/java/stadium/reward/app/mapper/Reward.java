package stadium.reward.app.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class Reward {

    @Autowired
    private SRAppRepository repository;

    // High-level selector: choose the right strategy based on stand name.
     
    public List<SRAppFan> rSelector() {
        List<SRAppFan> fans = repository.findFans();

        switch (stand.toUpperCase()) {
            case "EAST":
            case "WEST":
                return fcfs(fans, numSeats);               // First-Come-First-Served

            case "SOUTH":
                return randomlySelect(fans, numSeats);     // Pure random

            case "NORTH":
                return weightedRandom(fans, numSeats);     // Weighted random

            default:
                // Fallback: just take up to numSeats in original order
                int limit = Math.min(numSeats, fans.size());
                return new ArrayList<>(fans.subList(0, limit));
        }
    }

    // First-Come-First-Served (for East & West). Sort by reservationTime ascending and take the earliest numSeats fans.
    
    private List<SRAppFan> fcfs(List<SRAppFan> fans, int numSeats) {
        // Make a copy so we don't modify the original list
        List<SRAppFan> sorted = new ArrayList<>(fans);

        // Sort by reservationTime (earliest first)
        sorted.sort(Comparator.comparing(SRAppFan::getReservationTime));

        // Protect against numSeats > list size
        int limit = Math.min(numSeats, sorted.size());

        // Return a new list containing only the winners
        return new ArrayList<>(sorted.subList(0, limit));
    }

     //Pure random selection (for South). Shuffle the list and return the first numSeats fans.
     
    private List<SRAppFan> randomlySelect(List<SRAppFan> fans, int numSeats) {
        // Copy so we don't shuffle the original list
        List<SRAppFan> shuffled = new ArrayList<>(fans);

        // Randomize order in-place
        Collections.shuffle(shuffled);

        // Ensure we don't go out of bounds
        int limit = Math.min(numSeats, shuffled.size());

        // Return a new list with just the randomly chosen winners
        return new ArrayList<>(shuffled.subList(0, limit));
    }

    // Weighted random selection (for North). Military fans get a higher chance (weight) of being selected.
    
    private List<SRAppFan> weightedRandom(List<SRAppFan> fans, int numSeats) {
        if (fans.isEmpty()) {
            return List.of();
        }

        // 1. Build a map: occupationId -> fullName (e.g., 3 -> "Military")
        List<SRAppOccupation> occupations = repository.findOccupations();
        Map<Integer, String> occupationMap = new HashMap<>();
        for (SRAppOccupation occupation : occupations) {
            occupationMap.put(occupation.getOccupationId(), occupation.getFullName());
        }

        // 2. Build weighted list of fans:
        //    - Military fans appear multiple times
        //    - Non-military fans appear once
        List<SRAppFan> weightedList = new ArrayList<>();

        for (SRAppFan fan : fans) {
            String fullName = occupationMap.get(fan.getOccupationId());
            boolean isMilitary = fullName != null && fullName.equalsIgnoreCase("military");

            // 4-to-1 ratio: military fan has 4 "tickets" in the draw, others have 1
            int copies = isMilitary ? 4 : 1;

            for (int i = 0; i < copies; i++) {
                weightedList.add(fan);
            }
        }

        if (weightedList.isEmpty()) {
            return List.of();
        }

        // 3. Shuffle the weighted list so duplicates become biased chances
        Collections.shuffle(weightedList);

        // 4. Walk the weighted list, picking unique fans until we fill numSeats
        List<SRAppFan> winners = new ArrayList<>();
        Set<Integer> usedFanIds = new HashSet<>(); // ensure no fan wins twice

        for (SRAppFan candidate : weightedList) {
            Integer fanId = candidate.getFanId(); // assumes SRAppFan has getFanId()
            if (!usedFanIds.contains(fanId)) {
                winners.add(candidate);
                usedFanIds.add(fanId);
            }

            if (winners.size() == numSeats) {
                break; // stop once we have enough winners
            }
        }

        return winners;
    }
}
