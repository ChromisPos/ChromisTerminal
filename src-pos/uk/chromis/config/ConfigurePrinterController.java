/*
**    Chromis POS  - The New Dynamic Open Source POS
**
**    Copyright (c)2015-2025 
**    
**    Chromis and previous contributing parties (Unicenta & Openbravo)
**    http://www.chromis.co.uk
**
**    This file is part of Chromis POS Version Chromis V1.00.2003.12
**    
**    Chromis POS is free software: you can redistribute it and/or modify
**    it under the terms of the GNU General Public License as published by
**    the Free Software Foundation, either version 3 of the License, or
**    (at your option) any later version.
**
**    Chromis POS is distributed in the hope that it will be useful,
**    but WITHOUT ANY WARRANTY; without even the implied warranty of
**    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
**    GNU General Public License for more details.
**
**
**    You should have received a copy of the GNU General Public License
**    along with Chromis POS.  If not, see <http://www.gnu.org/licenses/>
**
**
 */
package uk.chromis.config;

import gnu.io.CommPortIdentifier;
import gnu.io.NoSuchPortException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javax.print.DocFlavor;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.StringParser;
import uk.chromis.start.MainPanelController;

/**
 *
 * @author John
 */
public class ConfigurePrinterController implements Initializable {

    //Comboboxes
    public ComboBox printer;
    public ComboBox port;
    public ComboBox systemPtrs;
    public ComboBox mode;

    public TextField javaPosPrinter;
    public TextField javaPosDrawer;

    public Label lblPrinter;
    public Label lblMode;
    public Label lblPort;

    private ObservableList<String> printers;
    private ObservableList<String> modes;
    private ObservableList<String> ports;
    private ObservableList<String> systemprinters;
    private ObservableList<String> systemprintersusb;
    private String ptr;
    private String selected;

    private String cssResource;
    private String returnString;
    private String openingPort;

    public void setCSSString(String cssResource) {
        this.cssResource = cssResource;
    }

    public BooleanProperty dirty = new SimpleBooleanProperty(false);

    public void setSelected(String selected) {
        this.selected = selected;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        port.setVisible(false);
        mode.setVisible(false);
        systemPtrs.setVisible(false);
        lblMode.setVisible(false);
        lblPort.setVisible(false);
        javaPosPrinter.setVisible(false);
        javaPosDrawer.setVisible(false);

        printers = FXCollections.observableArrayList("Not defined",
                "screen",
                "printer",
                "epson",
                "tmu220",
                "star",
                "ithaca",
                "surepos",
                "javapos");

        modes = FXCollections.observableArrayList("raw",
                "serial",
                "usb");

        // ports = FXCollections.observableArrayList(getPortNames());
        String[] printernames = getPrintNames();
        systemprinters = FXCollections.observableArrayList("(Default)", "(Show dialog)");
        systemprinters.addAll(printernames);

        systemprintersusb = FXCollections.observableArrayList();
        systemprintersusb.addAll(printernames);

        printer.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            lblMode.setText(resources.getString("lbl.mode"));
            lblPort.setText(resources.getString("lbl.port"));
            port.getSelectionModel().clearSelection();
            mode.getSelectionModel().clearSelection();
            systemPtrs.getSelectionModel().clearSelection();
            switch (printer.getSelectionModel().getSelectedItem().toString()) {
                case "printer":
                    port.setVisible(false);
                    mode.setVisible(false);
                    systemPtrs.setItems(systemprinters);
                    systemPtrs.setVisible(true);
                    lblMode.setVisible(false);
                    lblPort.setVisible(false);
                    javaPosPrinter.setVisible(false);
                    javaPosDrawer.setVisible(false);
                    break;
                case "screen":
                case "Not defined":
                    port.setVisible(false);
                    mode.setVisible(false);
                    systemPtrs.setVisible(false);
                    lblMode.setVisible(false);
                    lblPort.setVisible(false);
                    javaPosPrinter.setVisible(false);
                    javaPosDrawer.setVisible(false);
                    break;
                case "javapos":
                    port.setVisible(false);
                    mode.setVisible(false);
                    systemPtrs.setVisible(false);
                    lblMode.setText(resources.getString("lbl.printer"));
                    lblPort.setText(resources.getString("lbl.cashDrawer"));
                    lblMode.setVisible(true);
                    lblPort.setVisible(true);
                    javaPosPrinter.setLayoutX(100);
                    javaPosPrinter.setVisible(true);
                    javaPosDrawer.setLayoutX(100);
                    javaPosDrawer.setVisible(true);
                    break;
                default:
                    port.setVisible(false);
                    mode.setVisible(true);
                    systemPtrs.setVisible(false);
                    lblMode.setVisible(true);
                    lblPort.setVisible(false);
                    javaPosPrinter.setVisible(false);
                    javaPosDrawer.setVisible(false);
                    break;
            }

        });

        mode.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            lblMode.setText(resources.getString("lbl.mode"));
            lblPort.setText(resources.getString("lbl.port"));
            if (nw != null) {
                switch (mode.getSelectionModel().getSelectedItem().toString()) {
                    case "raw":
                    case "usb":
                        port.setVisible(false);
                        systemPtrs.setItems(systemprintersusb);
                        systemPtrs.setVisible(true);
                        lblPort.setVisible(false);
                        break;
                    case "serial":
                        port.setVisible(true);
                        systemPtrs.setVisible(false);
                        lblPort.setVisible(true);
                        break;
                }
            }
        });

        printer.getSelectionModel().select("Not Defined");
        printer.setItems(printers);
        setParameters(selected);
        mode.setItems(modes);
        systemPtrs.setItems(systemprinters);

        ports = FXCollections.observableArrayList(TerminalInfo.getFreePorts(port.getSelectionModel().getSelectedItem()));
        // ports.addAll(getLPTPorts());
        port.setItems(ports);

        openingPort = (port.getValue()) != null ? port.getValue().toString() : "";
        if ((port.getValue()) != null) {
            MainPanelController.addPort(port.getValue().toString());
        }
        ports = FXCollections.observableArrayList(MainPanelController.PORTS);
        //ports.addAll(FXCollections.observableArrayList(getLPTPorts()));
        FXCollections.sort(ports);

        port.setItems(ports);

        if (printer.getValue().equals("")) {
            printer.getSelectionModel().select("Not Defined");
            port.setVisible(false);
            mode.setVisible(false);
            lblMode.setVisible(false);
            lblPort.setVisible(false);
        }

        port.setStyle("-fx-font: 15px 'Tahoma';");
        systemPtrs.setStyle("-fx-font: 15px 'Tahoma';");
        printer.setStyle("-fx-font: 15px 'Tahoma';");
        mode.setStyle("-fx-font: 15px 'Tahoma';");

        switch (ptr) {
            case "receiptPrinter":
                lblPrinter.setText(resources.getString("lbl.printerReceipt"));
                setParameters(TerminalInfo.getReceiptPrinter());
                break;
            case "Printer1":
                lblPrinter.setText(resources.getString("lbl.printer1"));
                setParameters(TerminalInfo.getKitchenPrinter());
                break;
            case "Printer2":
                lblPrinter.setText(resources.getString("lbl.printer2"));
                setParameters(TerminalInfo.getKitchenPrinter2());
                break;
            case "Printer3":
                lblPrinter.setText(resources.getString("lbl.printer3"));
                setParameters(TerminalInfo.getKitchenPrinter2());
                break;
            case "Printer4":
                lblPrinter.setText(resources.getString("lbl.printer4"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer5":
                lblPrinter.setText(resources.getString("lbl.printer5"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer6":
                lblPrinter.setText(resources.getString("lbl.printer6"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer7":
                lblPrinter.setText(resources.getString("lbl.printer7"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer8":
                lblPrinter.setText(resources.getString("lbl.printer8"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer9":
                lblPrinter.setText(resources.getString("lbl.printer9"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            case "Printer10":
                lblPrinter.setText(resources.getString("lbl.printer10"));
                setParameters(TerminalInfo.getBarPrinter());
                break;
            default:
                lblPrinter.setText(resources.getString("lbl.printer"));
                setParameters("Not defined");
                break;
        }
    }

    private void setParameters(String params) {
        StringParser p = new StringParser(params);
        String sparam = p.nextToken(':');
        switch (sparam) {
            case "serial":
                printer.getSelectionModel().select("epson");
                mode.getSelectionModel().select(p.nextToken(','));
                port.getSelectionModel().select(p.nextToken(','));
                break;
            case "raw":
            case "usb":
                mode.getSelectionModel().select(p.nextToken(','));
                port.getSelectionModel().select(p.nextToken(','));
                systemPtrs.getSelectionModel().select(p.nextToken(':'));
                break;
            case "javapos":
                printer.getSelectionModel().select(sparam);
                javaPosPrinter.setText(p.nextToken(','));
                javaPosDrawer.setText(p.nextToken(','));
                break;
            case "printer":
                printer.getSelectionModel().select(sparam);
                systemPtrs.getSelectionModel().select(p.nextToken(':'));
                break;
            default:
                printer.getSelectionModel().select(sparam);
                mode.getSelectionModel().select(p.nextToken(','));
                if (mode.getValue().toString().equalsIgnoreCase("serial")) {
                    port.getSelectionModel().select(p.nextToken(','));
                } else {
                    systemPtrs.getSelectionModel().select(p.nextToken(','));
                }
                break;
        }
    }

    public void setPrinter(String ptr) {
        this.ptr = ptr;
    }

    private static String[] getPrintNames() {
        PrintService[] pservices = PrintServiceLookup.lookupPrintServices(DocFlavor.SERVICE_FORMATTED.PRINTABLE, null);
        String printers[] = new String[pservices.length];
        for (int i = 0; i < pservices.length; i++) {
            printers[i] = pservices[i].getName();
        }
        return printers;
    }

    private List<String> getLPTPorts() {
        List<String> temp = new ArrayList<>();
        try {
            int portNumber = 1;
            while (true) {
                CommPortIdentifier.getPortIdentifier("LPT" + portNumber);
                temp.add("LPT" + portNumber);
                portNumber++;
            }
        } catch (NoSuchPortException ex) {
            System.out.println("wewewewe");
        }
        return temp;
    }

    public String getParameter() {
        return returnString;
    }

    public void closeWindow() {
        returnString = null;
        Stage stage = (Stage) printer.getScene().getWindow();
        stage.close();
    }

    private void incompleteConfig() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(null);
        alert.setHeaderText(LocalResource.getString("alert.incompleteConfig"));
        alert.setContentText(LocalResource.getString("alert.resolveConfig"));
        alert.initStyle(StageStyle.UNDECORATED);
        alert.initModality(Modality.APPLICATION_MODAL);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(cssResource);
        dialogPane.getStyleClass().add("myDialog");
        alert.showAndWait();
    }

    public void handleExit() {
        switch (printer.getValue().toString()) {
            case "printer":
                if (systemPtrs.getSelectionModel().isEmpty()) {
                    incompleteConfig();
                    return;
                }
                returnString = "printer:" + systemPtrs.getValue();
                break;
            case "screen":
                returnString = "screen";
                break;
            case "Not defined":
                returnString = "Not defined";
                break;
            case "javapos":
                if ((javaPosPrinter.getText() == null || javaPosPrinter.getText().equals("")) && (javaPosDrawer.getText() == null || javaPosDrawer.getText().equals(""))) {
                    incompleteConfig();
                    return;
                }
                returnString = "javapos:" + javaPosPrinter.getText() + "," + javaPosDrawer.getText();
                break;
            default:
                if (port.getSelectionModel().isEmpty() && mode.getSelectionModel().isEmpty()) {
                    incompleteConfig();
                    return;
                }

                if (mode.getValue().toString().equalsIgnoreCase("serial") && port.getSelectionModel().isEmpty()) {
                    incompleteConfig();
                    return;
                }

                if ((mode.getValue().toString().equalsIgnoreCase("raw") || mode.getValue().toString().equalsIgnoreCase("usb"))
                        && systemPtrs.getSelectionModel().isEmpty()) {
                    incompleteConfig();
                    return;
                }

                switch (mode.getSelectionModel().getSelectedItem().toString()) {
                    case "raw":
                    case "usb":
                        returnString = printer.getValue().toString() + ":" + mode.getValue().toString() + "," + systemPtrs.getValue();
                        break;
                    case "serial":
                        returnString = printer.getValue().toString() + ":" + mode.getValue().toString() + "," + port.getValue().toString();
                        if (!port.getValue().toString().equalsIgnoreCase(openingPort)) {
                            //   TerminalDialogController.PORTS.remove(port.getValue().toString());
                        }
                        break;
                }
                break;
        }
        Stage stage = (Stage) printer.getScene().getWindow();
        stage.close();
    }

}
