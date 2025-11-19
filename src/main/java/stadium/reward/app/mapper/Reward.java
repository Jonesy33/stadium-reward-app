package stadium.reward.app.mapper;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import stadium.reward.app.mapper.SRAppRepository;
import stadium.reward.app.mapper.SRAppFan;
import stadium.reward.app.mapper.SRAppSeat;
import stadium.reward.app.mapper.SRAppStand;
import stadium.reward.app.mapper.SRAppOccupation;
import stadium.reward.app.mapper.SRAppRewardResult;
import stadium.reward.app.mapper.SRAppPriorityRule;

@Service
public class Reward {

    @Autowired
    private SRAppRepository repository;

    /**
     * Top-level orchestration. For every stand:
     *  - find eligible fans
     *  - find reserved seats not yet rewarded
     *  - if fans.size() <= seats -> everyone wins
     *  - else apply priority rule for that stand
     *  - assign seats arbitrarily (first available)
     *  - persist reward_result rows (append-only)
     */
    public List<SRAppRewardResult> runRewards() {
        List<SRAppFan> allFans = repository.findFans();
        List<SRAppSeat> allSeats = repository.findSeats();
        List<SRAppStand> allStands = repository.findStands();
        List<SRAppOccupation> occupations = repository.findOccupations();
        List<SRAppPriorityRule> priorityRules = repository.findPriorityRules();
        List<SRAppRewardResult> existingRewards = repository.findRewardResults();

        // Map occupationId -> fullName
        Map<Integer, String> occupationMap = occupations.stream()
            .collect(Collectors.toMap(SRAppOccupation::getOccupationId, SRAppOccupation::getFullName));

        // Map ruleId -> formula (if you want data-driven rules)
        Map<Integer, String> priorityRuleMap = priorityRules.stream()
            .collect(Collectors.toMap(SRAppPriorityRule::getPriorityRuleId,
                                      SRAppPriorityRule::getRuleFormula,
                                      (a,b) -> a));

        // Group fans by preferredStandId
        Map<Integer, List<SRAppFan>> fansByStand = allFans.stream()
            .collect(Collectors.groupingBy(SRAppFan::getPreferredStandId));

        // Group seats by standId
        Map<Integer, List<SRAppSeat>> seatsByStand = allSeats.stream()
            .collect(Collectors.groupingBy(SRAppSeat::getStandId));

        // Seats already used in reward_result -> exclude them
        Set<Integer> usedSeatIds = existingRewards.stream()
            .map(SRAppRewardResult::getSeatId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        List<SRAppRewardResult> newlyCreatedRewards = new ArrayList<>();

        // Process each stand independently
        for (SRAppStand stand : allStands) {
            int standId = stand.getStandId();
            List<SRAppFan> fans = fansByStand.getOrDefault(standId, Collections.emptyList());
            // Eligible seats are those with isReserved == true and not used already
            List<SRAppSeat> reservedSeats = seatsByStand.getOrDefault(standId, Collections.emptyList())
                    .stream()
                    .filter(s -> Boolean.TRUE.equals(s.isReserved())) // adjust getter as needed
                    .filter(s -> !usedSeatIds.contains(s.getSeatId()))
                    .collect(Collectors.toList());

            int seatCount = reservedSeats.size();

            if (seatCount == 0 || fans.isEmpty()) {
                continue; // nothing to do for this stand
            }

            List<SRAppFan> winners;
            // Determine rule formula: prefer rule from DB if present; fallback to stand position mapping
            String ruleFormula = null;
            if (stand.getPriorityRuleId() != null) {
                ruleFormula = priorityRuleMap.get(stand.getPriorityRuleId());
            }
            if (ruleFormula == null || ruleFormula.isBlank()) {
                ruleFormula = fallbackRuleFromStandPosition(stand.getStandPosition());
            }

            switch (ruleFormula.toUpperCase(Locale.ROOT)) {
                case "FCFS":
                case "FIRST_COME_FIRST_SERVED":
                    winners = fcfs(fans, seatCount);
                    break;
                case "RANDOM":
                    winners = randomlySelect(fans, seatCount);
                    break;
                case "WEIGHTED":
                case "WEIGHTED_RANDOM":
                    winners = weightedRandom(fans, seatCount, occupationMap);
                    break;
                default:
                    // safe fallback
                    winners = fcfs(fans, seatCount);
            }

            // Assign seats arbitrarily: pick first N reserved seats
            for (int i = 0; i < winners.size() && i < reservedSeats.size(); i++) {
                SRAppFan fan = winners.get(i);
                SRAppSeat seat = reservedSeats.get(i);

                SRAppRewardResult rr = new SRAppRewardResult();
                // set fields -- pick whichever fields exist in your DTO
                rr.setFanId(fan.getFanId());
                rr.setSeatId(seat.getSeatId());

                // persist (append-only)
                repository.saveRewardResult(rr);
                newlyCreatedRewards.add(rr);

                // mark seat as used in-memory to avoid double-assigning during this run
                usedSeatIds.add(seat.getSeatId());
            }
        }

        return newlyCreatedRewards;
    }

    private String fallbackRuleFromStandPosition(String standPosition) {
        if (standPosition == null) return "FCFS";
        switch (standPosition.toUpperCase(Locale.ROOT)) {
            case "EAST":
            case "WEST":
                return "FCFS";
            case "SOUTH":
                return "RANDOM";
            case "NORTH":
                return "WEIGHTED";
            default:
                return "FCFS";
        }
    }

    // First-Come-First-Served: sort by reservationTime ascending and take earliest N
    private List<SRAppFan> fcfs(List<SRAppFan> fans, int numSeats) {
        List<SRAppFan> sorted = new ArrayList<>(fans);
        sorted.sort(Comparator.comparing(SRAppFan::getReservationTime));
        int limit = Math.min(numSeats, sorted.size());
        return new ArrayList<>(sorted.subList(0, limit));
    }

    // Pure random
    private List<SRAppFan> randomlySelect(List<SRAppFan> fans, int numSeats) {
        List<SRAppFan> shuffled = new ArrayList<>(fans);
        Collections.shuffle(shuffled);
        int limit = Math.min(numSeats, shuffled.size());
        return new ArrayList<>(shuffled.subList(0, limit));
    }

    // Weighted random: military => 4x tickets; others 1x
    private List<SRAppFan> weightedRandom(List<SRAppFan> fans, int numSeats, Map<Integer, String> occupationMap) {
        if (fans.isEmpty()) return Collections.emptyList();

        // Build weighted list
        List<SRAppFan> weighted = new ArrayList<>();
        for (SRAppFan f : fans) {
            String occ = occupationMap.get(f.getOccupationId());
            boolean isMilitary = occ != null && occ.equalsIgnoreCase("Military");
            int copies = isMilitary ? 4 : 1;
            for (int i = 0; i < copies; i++) weighted.add(f);
        }

        if (weighted.isEmpty()) return Collections.emptyList();

        // Shuffle weighted tickets
        Collections.shuffle(weighted);

        // Walk and pick unique fans
        List<SRAppFan> winners = new ArrayList<>();
        Set<Integer> seenFanIds = new HashSet<>();
        for (SRAppFan candidate : weighted) {
            if (candidate == null) continue;
            Integer id = candidate.getFanId();
            if (!seenFanIds.contains(id)) {
                winners.add(candidate);
                seenFanIds.add(id);
            }
            if (winners.size() == numSeats) break;
        }

        // If we didn't fill due to weight-list exhaustion, fill randomly from remaining fans
        if (winners.size() < numSeats) {
            List<SRAppFan> remaining = fans.stream()
                .filter(f -> !seenFanIds.contains(f.getFanId()))
                .collect(Collectors.toList());
            Collections.shuffle(remaining);
            for (SRAppFan r : remaining) {
                winners.add(r);
                if (winners.size() == numSeats) break;
            }
        }

        return winners;
    }
}