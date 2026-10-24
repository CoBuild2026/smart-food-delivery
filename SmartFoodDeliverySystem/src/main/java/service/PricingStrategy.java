package service;

import domain.Order;
public interface PricingStrategy {
	
	double calculateFinalPrice(Order order);
}
