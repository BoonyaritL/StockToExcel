package gui;


import javax.swing.*;

import core.Data;
import core.ExcelCreator;
import core.Parser;

	/* 
	 *  
	 */

public class GuiActions {
			
    private final GuiInterface gui;
    private String range = "1y";
    private String interval = "1d";
    private Data data;

    public GuiActions(GuiInterface gui) {
        this.gui = gui;
    }

    public void onSearch(String symbol) {
        java.util.Optional.ofNullable(new Parser().getData(symbol, range, interval))
            .ifPresentOrElse(
                result -> {
                    this.data = result;
                    gui.showData(result);
                },
                () -> gui.showError("Enter a valid ticker symbol")
            );
    }

    public void onRangeSelected(JComboBox<String> box) {
        java.util.Optional.ofNullable(box.getSelectedItem())
            .map(Object::toString)
            .ifPresent(s -> this.range = s);
    }

    public void onIntervalSelected(JComboBox<String> box) {
        java.util.Optional.ofNullable(box.getSelectedItem())
            .map(Object::toString)
            .ifPresent(s -> this.interval = s);
    }

    public void onCreateExcel(Boolean[] settings) {
        FXFileChooserHelper.openFileChooser(data.getName() + "_" + range + ".xlsx", file -> {
            ExcelCreator creator = new ExcelCreator(data, settings);
            try (var out = new java.io.FileOutputStream(file)) {
                creator.createWorkbook().write(out);
                gui.showSaved();
            } catch (Exception e) {
                gui.showError("File being used");
            }
        });
    }


}
