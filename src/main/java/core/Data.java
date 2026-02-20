package core;


import java.util.Date;
import java.util.List;


public class Data {
	
	/*   
	 * The class Data provides an object of type Data. The instance of Data stores the lists of values
	 * of the requested stock product and its meta data.
	 * 
	 */
	
	private List<Date> date;
	private List<Double> open;
	private List<Double> high;
	private List<Double> low;
	private List<Double> close;
	private List<Double> adjClose;
	
	private String name;
	private String currency;
	private String exchangeName;
	private Double marketPrice;
	private String  instrumentType;
    
	public Data (List<Date> date, 
    			List<Double> open, 
    			List<Double> high, 
    			List<Double> low, 
    			List<Double> close,
    			List<Double> adjClose,
    			String name, String currency, String exchangeName,  String instrumentType, Double marketPrice) {
    // VALUES	
    	this.date = date;
    	this.open = open;
    	this.high = high;
    	this.low = low;
    	this.close = close;
    	this.adjClose = adjClose;
    //META	
    	this.name = name;    	
    	this.currency = currency;
    	this.exchangeName = exchangeName;
    	this.marketPrice = marketPrice;
    	this.instrumentType =  instrumentType;
 
    }


	public List<Date> getDate() {
		return date;
	}


	public void setDate(List<Date> date) {
		this.date = date;
	}


	public List<Double> getOpen() {
		return open;
	}


	public void setOpen(List<Double> open) {
		this.open = open;
	}


	public List<Double> getHigh() {
		return high;
	}


	public void setHigh(List<Double> high) {
		this.high = high;
	}


	public List<Double> getLow() {
		return low;
	}


	public void setLow(List<Double> low) {
		this.low = low;
	}


	public List<Double> getClose() {
		return close;
	}


	public void setClose(List<Double> close) {
		this.close = close;
	}


	public List<Double> getAdjClose() {
		return adjClose;
	}


	public void setAdjClose(List<Double> adjClose) {
		this.adjClose = adjClose;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public String getCurrency() {
		return currency;
	}


	public void setCurrency(String currency) {
		this.currency = currency;
	}


	public String getExchangeName() {
		return exchangeName;
	}


	public void setExchangeName(String exchangeName) {
		this.exchangeName = exchangeName;
	}


	public Double getMarketPrice() {
		return marketPrice;
	}


	public void setMarketPrice(Double marketPrice) {
		this.marketPrice = marketPrice;
	}


	public String getInstrumentType() {
		return instrumentType;
	}


	public void setInstrumentType(String instrumentType) {
		this.instrumentType = instrumentType;
	}
	
	

}