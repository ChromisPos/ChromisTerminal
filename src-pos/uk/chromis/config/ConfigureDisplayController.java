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

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.StringParser;
import uk.chromis.start.MainPanelController;

/**
 *
 * @author John
 */
public class ConfigureDisplayController implements Initializable {

    //Comboboxes
    public ComboBox display;
    public ComboBox port;

    public Button btnExit;

    public TextField javaPosDisplay;

    public Label lblPort;

    private ObservableList<String> displays;
    private ObservableList<String> ports;

    private String cssResource;
    private String returnString;
    private String selected;
    private String openingPort;

    public void setCSSString(String cssResource) {
        this.cssResource = cssResource;
    }

    public void setSelected(String selected) {
        this.selected = selected;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        port.setVisible(false);
        lblPort.setVisible(false);

        // screenId.valueProperty().addListener((obs, oldValue, newValue) -> dirty.setValue(true));
        displays = FXCollections.observableArrayList("Not defined",
                "dual screen",
                "window",
                "javapos",
                "epson",
                "ld200",
                "surepost"
        );

        display.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            lblPort.setText(resources.getString("lbl.port"));
            switch (display.getSelectionModel().getSelectedItem().toString()) {
                case "window":
                    port.setVisible(false);
                    lblPort.setVisible(false);
                    javaPosDisplay.setVisible(false);
                    break;
                case "dual screen":
                    port.setVisible(false);
                    lblPort.setVisible(false);
                    javaPosDisplay.setVisible(false);
                    break;
                case "Not defined":
                    port.setVisible(false);
                    lblPort.setVisible(false);
                    javaPosDisplay.setVisible(false);
                    break;
                case "javapos":
                    lblPort.setText(resources.getString("lbl.display"));
                    port.setVisible(false);
                    lblPort.setVisible(true);
                    javaPosDisplay.setVisible(true);
                    javaPosDisplay.setLayoutX(95);
                    break;
                default:
                    port.setVisible(true);
                    lblPort.setVisible(true);
                    javaPosDisplay.setVisible(false);
                    break;
            }
        });

        display.setItems(displays);
        display.getSelectionModel().select("Not defined");
        setParameters(selected);

        openingPort = (port.getValue()) != null ? port.getValue().toString() : "";
        if ((port.getValue()) != null) {
            MainPanelController.addPort(port.getValue().toString());
        }
        ports = FXCollections.observableArrayList(MainPanelController.PORTS);
        port.setItems(MainPanelController.PORTS);

        display.setStyle("-fx-font: 15px 'Tahoma';");
        port.setStyle("-fx-font: 15px 'Tahoma';");

    }

    private void setParameters(String params) {
        StringParser p = new StringParser(params);
        String sparam = p.nextToken(':');
        switch (sparam) {
            case "javapos":
                display.getSelectionModel().select(sparam);
                javaPosDisplay.setText(p.nextToken(','));
                break;
            case "printer":
                display.getSelectionModel().select(sparam);
                break;
            default:
                display.getSelectionModel().select(sparam);
                p.nextToken(',');
                port.getSelectionModel().select(p.nextToken(','));
                break;
        }
    }

    public String getParameter() {
        return returnString;
    }

    public void closeWindow() {
        returnString = null;
        Stage stage = (Stage) btnExit.getScene().getWindow();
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
        switch (display.getValue().toString()) {
            case "Not defined":
                returnString = "Not defined";
                break;
            case "window":
                returnString = "window";
                break;
            case "dual screen":
                returnString = "dual screen";
                break;
            case "javapos":
                //   if (javaPosDisplay.getText().isBlank()) {    
                if (javaPosDisplay.getText() == null || javaPosDisplay.getText().equals("")) {
                    incompleteConfig();
                    return;
                }
                returnString = "javapos:" + javaPosDisplay.getText();
                break;
            default:
                if (port.getSelectionModel().isEmpty()) {
                    incompleteConfig();
                    return;
                }
                returnString = display.getValue().toString() + ":serial," + port.getValue().toString();
                if (!port.getValue().toString().equalsIgnoreCase(openingPort)) {
                    //   TerminalDialogController.PORTS.remove(port.getValue().toString());
                }
                break;
        }

        Stage stage = (Stage) btnExit.getScene().getWindow();
        stage.close();
    }

}
