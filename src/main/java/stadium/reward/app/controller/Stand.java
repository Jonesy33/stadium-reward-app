package stadium.reward.app.controller;

import java.util.List;

import stadium.reward.app.controller.Seat;

public class Stand {
	public Stand(String position, String discount_price, List<Seat> seats) {
		super();
		this.position = position;
		this.discount_price = discount_price;
		this.seats = seats;
	}
	
	
	private String position;
	private String discount_price;
	private List<Seat> seats;
	
	
	
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getDiscountPrice() {
		return discount_price;
	}
	public void setDiscountPrice(String discount_price) {
		this.discount_price = discount_price;
	}
	
	public List<Seat> getSeats() {
		return seats;
	}
	public void setSeats(List<Seat> seats) {
		this.seats = seats;
	}
	public String getCountSeats() {
		return String.valueOf(seats.size());
	}
	
	@Override
	public String toString() {
		return "Stand [position=" + position + ", discount_price=" + discount_price + ", seats="
				+ seats.toString() + "]";
	}
	
	

}
