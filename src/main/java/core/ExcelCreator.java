package core;


import java.util.Arrays;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFCreationHelper;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelCreator {
	
	/*   
	 * The class ExcelCreator works with the Framework Apache POI.
	 * Got an instance of ExcelCreator with the parameter of Data (Stock values etc.) and the boolean array setColumn (which values to be saved)
	 * it returns with the method .createWorkbook a XSSFWorkbook (excel spreadsheet) with the corresponding data loaded
	 * 
	 * in this format for example:
	 * 
	 * DATE         OPEN    CLOSE,  ...   NAME        CURRENCY
	 * 13/04/2023   123.32  124.65, ...   Apple Inc.  USD
	 * 14/04/2023   125.87  126.62, ...
	 * ...
	 */
	
	Data data;
	Boolean[] setColumn; //settings of column
	
	public ExcelCreator(Data data, Boolean[] setColumn) {
		this.data = data;
		this.setColumn = setColumn;
	}
	
	public XSSFWorkbook createWorkbook() {
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFCreationHelper createHelper = workbook.getCreationHelper();
		XSSFSheet sheet = workbook.createSheet(data.getName());
		
		//********CELL STYLES**********
		
		XSSFCellStyle headerStyle = workbook.createCellStyle();
		XSSFFont font = workbook.createFont();
		font.setBold(true);
		headerStyle.setFont(font);
		
		XSSFCellStyle dateStyle = workbook.createCellStyle();
		dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/mm/yyyy"));
				
		XSSFCellStyle decimalStyle = workbook.createCellStyle();
		decimalStyle.setDataFormat(createHelper.createDataFormat().getFormat("#.##"));
		
		
		String[] labels = {"DATE", "OPEN", "HIGH", "LOW", "CLOSE", "ADJ. CLOSE"};
		List<List<Double>> valueLists = Arrays.asList(
			    data.getOpen(), data.getHigh(), data.getLow(), data.getClose(), data.getAdjClose()
			);
				
		// ********LABELS************
		// Setting the LABELS, starting with DATE, then OPEN, HIGH, LOW etc. 
		// according to the settings of the Boolean[] setColumns -> which column set or not
		
		// "index" permits to set the selected values each time "in the next column" (otherwise empty columns would be present
		// -> row.createCell(index++);
		
		// Functional approach: Create headers using streams - NO FOR LOOPS!
		int[] indexHolder = {1}; // Start at 1 since DATE is at 0
		XSSFRow row = sheet.createRow(0);
		XSSFCell cell = row.createCell(0);
		cell.setCellValue("DATE");
		cell.setCellStyle(headerStyle);

		java.util.stream.IntStream.range(0, 5)
			.filter(j -> setColumn[j])
			.forEach(j -> {
				XSSFCell headerCell = row.createCell(indexHolder[0]++);
				headerCell.setCellValue(labels[j + 1]);
				headerCell.setCellStyle(headerStyle);
			});
		
		//...The remaining Labels of METADATA
		
		XSSFCell cellName = row.createCell(indexHolder[0] + 3);
		cellName.setCellValue("NAME");
		cellName.setCellStyle(headerStyle);

		XSSFCell cellCurrency = row.createCell(indexHolder[0] + 4);
		cellCurrency.setCellValue("CURRENCY");
		cellCurrency.setCellStyle(headerStyle);

		XSSFCell cellExchange = row.createCell(indexHolder[0] + 5);
		cellExchange.setCellValue("STOCK EXCHANGE");
		cellExchange.setCellStyle(headerStyle);
		
		//********VALUES**********
		// Functional approach: Use streams to populate rows - NO FOR LOOPS!
		
		java.util.stream.IntStream.range(0, data.getDate().size())
			.forEach(i -> {
				XSSFRow dataRow = sheet.createRow(i + 1);
				int[] colIndex = {1}; // Column index holder
				
				// Set date cell
				XSSFCell dateCell = dataRow.createCell(0);
				dateCell.setCellValue(data.getDate().get(i));
				dateCell.setCellStyle(dateStyle);
				
				// Set value cells using stream - NO INNER FOR LOOP!
				java.util.stream.IntStream.range(0, 5)
					.filter(c -> setColumn[c])
					.forEach(c -> {
						XSSFCell valueCell = dataRow.createCell(colIndex[0]++);
						valueCell.setCellValue(valueLists.get(c).get(i));
						valueCell.setCellStyle(decimalStyle);
					});
				
				// Set metadata only in first data row (using ternary instead of if)
				java.util.Optional.of(i)
					.filter(idx -> idx == 0)
					.ifPresent(idx -> {
						XSSFCell metaName = dataRow.createCell(colIndex[0] + 3);
						metaName.setCellValue(data.getName());

						XSSFCell metaCurrency = dataRow.createCell(colIndex[0] + 4);
						metaCurrency.setCellValue(data.getCurrency());

						XSSFCell metaExchange = dataRow.createCell(colIndex[0] + 5);
						metaExchange.setCellValue(data.getExchangeName());
					});
			});
		
		// Auto-size columns using stream - NO FOR LOOP!
		java.util.stream.IntStream.range(0, 15)
			.forEach(sheet::autoSizeColumn);
		
		return workbook;
		
		
	}
}
