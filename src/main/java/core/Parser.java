package core;


import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Parser {
	/*
	 *   
	 * 
	 * The Class Parser provides extracting data making a query into Yahoo Finance database.
	 * The extraction of Json data is done with Gson framework.  
	 * Data are stored as a set of arrays of values (dates, quotes etc.) and meta-datas (name, currency, etc.)
	 * -> see the class Data
	 * 
	 */

	
	@SuppressWarnings("deprecation")
	public Data getData(String symbol, String range, String interval) {
		
		// the intervals permitted are "1y","2y","5y","10y","ytd","max", however the user can pass the interval "1mo*"
		// "1mo*" will set all the last days of each month.
		// to get all the last days it will be needed 1d as interval, then the "last day check" will occur later in the class
                            
		String finalUrlStr = "1mo*".equals(interval)
			? "https://query1.finance.yahoo.com/v8/finance/chart/" + symbol + "?range=" + range + "&interval=1d"
			: "https://query1.finance.yahoo.com/v8/finance/chart/" + symbol + "?range=" + range + "&interval=" + interval;
		
		try {
			URL url = new URL(finalUrlStr);
			
			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
			//acting as a real user
			connection.setRequestProperty("User-Agent", 
	                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)");
			
			// the Json message is read with the Buffered reader and stored as a String
			BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(connection.getInputStream()));
			String json = in.lines().collect(java.util.stream.Collectors.joining("\n"));
			in.close();
			
			//Extracting all necessary data from the Json "tree" using Gson library. 
			//A Json will look like this:
			/*
			 {
  				"chart": {
    				"result": [
      					{
        				"meta": {
          				"currency": "USD",
          				"symbol": "AAPL",
          				"fullExchangeName": "NasdaqGS",
          				...
          				 "indicators": {
          				"quote": [
            					{
              					"high": [215.240005493164],
              					"low": [213.399993896484],
              					"open": [214.699996948242],
              					"volume": [40219700],
              					"close": [213.880004882813]
            					}
          					],
          				"adjclose": [
            			{
              					"adjclose": [213.880004882813]
						...
			 */
			
			Gson gson = new Gson(); 
			JsonObject root = gson.fromJson(json.toString(), JsonObject.class);
			JsonObject chart = root.getAsJsonObject("chart");
			JsonObject result = chart.getAsJsonArray("result").get(0).getAsJsonObject();
			
			JsonObject meta = result.getAsJsonObject("meta");
			
			String currency = meta.get("currency").getAsString();
			String name = meta.get("shortName").getAsString();
			String exchangeName = meta.get("fullExchangeName").getAsString(); 
			String instrumentType = meta.get("instrumentType").getAsString();
			Double marketPrice = meta.get("regularMarketPrice").getAsDouble();

			JsonArray timestamp = result.getAsJsonArray("timestamp");
			JsonObject indicators = result.getAsJsonObject("indicators");
			JsonArray JsonadjClose = indicators.getAsJsonArray("adjclose")
                    .get(0).getAsJsonObject()
                    .getAsJsonArray("adjclose");
			JsonArray JsonOpen = indicators.getAsJsonArray("quote").get(0).getAsJsonObject().getAsJsonArray("open");
			JsonArray JsonHigh = indicators.getAsJsonArray("quote").get(0).getAsJsonObject().getAsJsonArray("high");
			JsonArray JsonLow = indicators.getAsJsonArray("quote").get(0).getAsJsonObject().getAsJsonArray("low");
			JsonArray JsonClose = indicators.getAsJsonArray("quote").get(0).getAsJsonObject().getAsJsonArray("close");
	        
			// Functional approach: Create a record to hold stock data point
			record StockDataPoint(Date date, double open, double high, double low, double close, double adjClose) {}
			
			// Helper function to check if index is valid and not null
			java.util.function.BiPredicate<JsonArray, Integer> isValidAt = (arr, idx) -> 
				arr.size() > idx && !arr.get(idx).isJsonNull();
			
			// Stream-based data collection - NO FOR LOOPS!
			List<StockDataPoint> dataPoints = java.util.stream.IntStream.range(0, timestamp.size())
				.filter(i -> isValidAt.test(JsonadjClose, i) 
						  && isValidAt.test(JsonOpen, i)
						  && isValidAt.test(JsonHigh, i)
						  && isValidAt.test(JsonLow, i)
						  && isValidAt.test(JsonClose, i))
				.mapToObj(i -> new StockDataPoint(
					new Date(timestamp.get(i).getAsLong() * 1000L),
					JsonOpen.get(i).getAsDouble(),
					JsonHigh.get(i).getAsDouble(),
					JsonLow.get(i).getAsDouble(),
					JsonClose.get(i).getAsDouble(),
					JsonadjClose.get(i).getAsDouble()
				))
				.collect(java.util.stream.Collectors.toList());
			
			// Functional month-end filtering (if "1mo*" interval)
			List<StockDataPoint> finalDataPoints = "1mo*".equals(interval)
				? java.util.stream.IntStream.range(1, dataPoints.size())
					.filter(i -> {
						Calendar prevCal = Calendar.getInstance();
						prevCal.setTime(dataPoints.get(i - 1).date());
						Calendar currCal = Calendar.getInstance();
						currCal.setTime(dataPoints.get(i).date());
						int prevMonth = prevCal.get(Calendar.MONTH);
						int currMonth = currCal.get(Calendar.MONTH);
						return (prevMonth < currMonth) || (prevMonth == 11 && currMonth == 0);
					})
					.mapToObj(i -> dataPoints.get(i - 1))
					.collect(java.util.stream.Collectors.toList())
				: dataPoints;
			
			// Extract lists using streams - NO MANUAL LOOPS!
			List<Date> dates = finalDataPoints.stream().map(StockDataPoint::date).collect(java.util.stream.Collectors.toList());
			List<Double> open = finalDataPoints.stream().map(StockDataPoint::open).collect(java.util.stream.Collectors.toList());
			List<Double> high = finalDataPoints.stream().map(StockDataPoint::high).collect(java.util.stream.Collectors.toList());
			List<Double> low = finalDataPoints.stream().map(StockDataPoint::low).collect(java.util.stream.Collectors.toList());
			List<Double> close = finalDataPoints.stream().map(StockDataPoint::close).collect(java.util.stream.Collectors.toList());
			List<Double> adjClose = finalDataPoints.stream().map(StockDataPoint::adjClose).collect(java.util.stream.Collectors.toList());
			
			// Return data - using ternary instead of if-else
			return new Data(dates, open, high, low, close, adjClose, name, currency, exchangeName, instrumentType, marketPrice);
	        
		} catch (IOException e) {
			
			System.err.println("Error loading datas: " + e.getMessage());
			return null;
			
		} catch (java.lang.UnsupportedOperationException e) {		
			
			System.err.println("a Json data is null: " + e.getMessage());
			return null;	
			
		}
		
		
		
	}
}
