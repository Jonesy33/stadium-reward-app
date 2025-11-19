package stadium.reward.app.controller;

public class Seat {

	public Seat(String identifier) {
		super();
		this.identifier = identifier;
	}
	
	private String identifier;
	
	public String getIdentifier() {
		return identifier;
	}
	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}
	
	@Override
	public String toString() {
		return "Seat [identifier=" + identifier +"]";
	}
	

}

