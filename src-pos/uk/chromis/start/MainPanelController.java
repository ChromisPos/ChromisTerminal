/*
**    Chromis Administration  - Open Source Point of Sale
**
**    This file is part of Chromis Administration Version Chromis V1.5.5
**
**    Copyright (c) 2015-2025 Chromis & previous Openbravo POS related works   
**
**    https://www.chromis.co.uk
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
**    You should have received a copy of the GNU General Public License
**    along with Chromis POS.  If not, see <http://www.gnu.org/licenses/>
**
 */
package uk.chromis.start;

import com.fazecast.jSerialComm.SerialPort;
import uk.chromis.custom.controls.CustomLabel;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.commons.dbmanager.DbUser;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.config.ConfigPanelController;
import uk.chromis.config.OtherDevicesPanelController;
import uk.chromis.config.PrinterPanelController;
import uk.chromis.config.TerminalDatabaseController;
import uk.chromis.pos.dialogs.JAlertPane;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class MainPanelController implements Initializable {

    public Pane configPane;
    public AnchorPane anchorPane;
    public VBox selectionPanel;
    public VBox buttonPanel;
    public Label selection1;
    public Label selection2;
    public Pane custom1;
    public CustomLabel currentLabel;
    public Separator separator;

    protected BooleanProperty dirty = new SimpleBooleanProperty();
    private TerminalDatabaseController databaseController;
    private ConfigPanelController configController;
    private PrinterPanelController printerController;
    private OtherDevicesPanelController otherDevicesController;

    private final Pane printerPane = new Pane();
    private final Pane databasePane = new Pane();
    private final Pane terminalPane = new Pane();
    private final Pane otherDevicesPane = new Pane();

    public Label lblTitle;
    public Label lblVersion;

    private DbUser dbUser = new DbUser();
    private CustomLabel databaseSettings;
    private CustomLabel terminalSettings;
    private CustomLabel terminalPrinters;
    private CustomLabel OtherDevicesOptions;

    private String cssResource;

    public static ObservableList<String> PORTS = FXCollections.observableArrayList();

    public static void addPort(String port) {
        if (!PORTS.contains(port)) {
            PORTS.add(port);
        }
    }

//    public static double getScreenLocation() {
//        return anchorPane.getLayoutX();
//    }
    public MainPanelController(DbUser dbUser) {
        this.dbUser = dbUser;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        StringBuilder connection = new StringBuilder();
        connection.append(LocalResource.getString("lbl.terminalConfig"));

        lblTitle.setText(connection.toString());
        lblVersion.setText("Version : " + LocalResource.APP_VERSION);
        separator.prefWidthProperty().bind(anchorPane.widthProperty().subtract(4));

        selectionPanel.setPrefWidth(210);
        buttonPanel.setPrefWidth(210);
        selectionPanel.prefHeightProperty().bind(anchorPane.heightProperty().subtract(100));
        configPane.prefHeightProperty().bind(anchorPane.heightProperty());
        configPane.prefWidthProperty().bind(anchorPane.widthProperty().subtract(210));
        configPane.setLayoutX(210);
        configPane.setLayoutY(35);

        //Create the area labels
        databaseSettings = new CustomLabel(LocalResource.getString("tab.database"));
        terminalSettings = new CustomLabel(LocalResource.getString("tab.terminalConfig"));
        terminalPrinters = new CustomLabel(LocalResource.getString("tab.terminalPrinters"));
        OtherDevicesOptions = new CustomLabel(LocalResource.getString("tab.otherDevices"));

        CustomLabel saveConfig = new CustomLabel(LocalResource.getString("btn.save"));
        CustomLabel exitConfig = new CustomLabel(LocalResource.getString("btn.exit"));

        currentLabel = databaseSettings;
        currentLabel.setSelected(true);
        addListener(databaseSettings, databasePane);
        addListener(terminalSettings, terminalPane);
        addListener(terminalPrinters, printerPane);
        addListener(OtherDevicesOptions, otherDevicesPane);

        selectionPanel.getChildren().add(databaseSettings);
        selectionPanel.getChildren().add(terminalSettings);
        selectionPanel.getChildren().add(terminalPrinters);
        selectionPanel.getChildren().add(OtherDevicesOptions);

//
        saveConfig.setOnMouseClicked((MouseEvent event) -> {
            doSave();
        });

        exitConfig.setOnMouseClicked((MouseEvent event) -> {
            handleExit();
        });

        buttonPanel.getChildren().add(saveConfig);
        buttonPanel.getChildren().add(exitConfig);

        databaseController = (TerminalDatabaseController) getController(databasePane, "/uk/chromis/config/TerminalDatabase.fxml");
        databaseController.setdbUser(dbUser);

        configController = (ConfigPanelController) getController(terminalPane, "/uk/chromis/config/ConfigPanel.fxml");
        configController.setdbUser(dbUser);
        dirty.bindBidirectional(configController.dirty);

        printerController = (PrinterPanelController) getController(printerPane, "/uk/chromis/config/PrinterPanel.fxml");
        dirty.bindBidirectional(printerController.dirty);

        otherDevicesController = (OtherDevicesPanelController) getController(otherDevicesPane, "/uk/chromis/config/OtherDevicesPanel.fxml");
        dirty.bindBidirectional(otherDevicesController.dirty);

        configPane.getChildren().add(databasePane);

        PORTS = FXCollections.observableArrayList(Arrays.stream(SerialPort.getCommPorts())
                .map(SerialPort::getSystemPortName)
                .collect(Collectors.toList()));
        PORTS = FXCollections.observableArrayList(TerminalInfo.getFreePorts(null));

    }

    private Object getController(Pane pane, String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml), LocalResource.resources);
            Parent root = loader.load();
            pane.getChildren().add(root);
            root.setLayoutX(5);
            root.setLayoutY(5);
            pane.setUserData(loader.getController());
            return (loader.getController());
        } catch (IOException ex) {
            String[] result = ex.getMessage().split("\n", 2);
            showAlert(2, "", "Error loading FXML : " + fxml, result[0], 0);
        }
        return null;
    }

    private int showAlert(int alertType, String title, String header, String context, int option) {

        Alert alert = null;
        switch (alertType) {
            case 0:
                alert = new Alert(AlertType.WARNING);
                break;
            case 1:
                alert = new Alert(AlertType.INFORMATION);
                break;
            case 2:
                alert = new Alert(AlertType.ERROR);
                break;
            default:
                alert = new Alert(AlertType.CONFIRMATION);
                alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
                break;
        }

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(context);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.initModality(Modality.APPLICATION_MODAL);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(cssResource);

        alert.showAndWait();

        return 0;

    }

    private void addListener(CustomLabel customLabel, Pane pane) {
        customLabel.setOnMouseClicked((MouseEvent event) -> {
            currentLabel.setSelected(false);
            customLabel.setSelected(true);
            currentLabel = customLabel;
            configPane.getChildren().clear();
            configPane.getChildren().add(pane);
        });
    }

    public void doSave() {
        doSave(false);
    }

    public void doSave(Boolean closing) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        databaseController.save();
        if (databaseController.configSaved()) {
            configController.save();
            otherDevicesController.save();
            printerController.save();

            JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                    null,
                    LocalResource.getString("alert.savedConfig"),
                    LocalResource.getString("alert.restart"),
                    JAlertPane.OK_OPTION, true,
                    (Stage) anchorPane.getScene().getWindow());

            dirty.setValue(false);
        }
    }

    public void handleExit() {      
        Alert alert = new Alert(Alert.AlertType.WARNING);
        if (dirty.getValue()) {
            if (JAlertPane.showAlertDialog(JAlertPane.ERROR,
                    null,
                    LocalResource.getString("alert.unsavedSettings"),
                    LocalResource.getString("alert.saveConfig"),
                    JAlertPane.YES_NO_OPTION, true, (Stage) anchorPane.getScene().getWindow()) == 5) {
                doSave(true);
            }
        }
        System.exit(0);
    }

    public Boolean isDirty() {
        return dirty.getValue();
    }

    public void setDirty(Boolean value) {
        dirty.setValue(value);
    }

}
