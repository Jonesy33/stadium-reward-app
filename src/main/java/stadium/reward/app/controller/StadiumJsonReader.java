package stadium.reward.app.controller;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class StadiumJsonReader {
	
	public static List<Stand> main() throws IOException, ParseException {
		List<Stand> result = readJSON();
		
		return result; 
	}
	
	private static List<Stand> readJSON() throws FileNotFoundException, IOException, ParseException {
		List<Stand> ret = new ArrayList<Stand>();
		
		String root = "c:\\Development\\eclipse-workspace\\ITC475\\stadium-reward-app\\";
		String filePath = root + "stadium.json";
		
		FileReader reader = new FileReader(filePath);
		JSONParser parser = new JSONParser();
		Object obj = parser.parse(reader);
		JSONObject jsonObject = (JSONObject) obj;
		
		List stands = (List) jsonObject.get("stands");
		
		for(Object stand_obj: stands) {
			JSONObject stand_json = (JSONObject) stand_obj;
			String position = (String) stand_json.get("position");
			String discount_price = (String) stand_json.get("discount_price");
			List reserved_seats = (List) stand_json.get("reserved_seats");
			List<Seat> seats = new ArrayList<Seat>();
			for(Object reserved_seat_obj: reserved_seats) {
				JSONObject reserved_seat_json = (JSONObject) reserved_seat_obj;
				String identifier = (String) reserved_seat_json.get("identifier");
				Seat seat = new Seat(identifier);
				seats.add(seat);
			}
			
			Stand stand = new Stand(position, discount_price, seats);
			System.out.println(stand);
			ret.add(stand);
		}
		
		return ret;
	}
	
}
