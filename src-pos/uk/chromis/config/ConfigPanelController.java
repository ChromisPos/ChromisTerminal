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

import java.net.InetAddress;
import java.util.HashMap;
import java.net.URL;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.controlsfx.control.ToggleSwitch;
import uk.chromis.commons.dbmanager.DbUser;
import uk.chromis.commons.dbmanager.DbUtils;
import uk.chromis.commons.utils.TerminalInfo;



import uk.chromis.pos.forms.AppConfig;

/**
 * FXML Controller class
 *
 * @author John.Lewis
 */
public class ConfigPanelController implements Initializable, BaseController {

    public ComboBox posType;
    public ComboBox terminalLocation;

    public Label ticketExample;

    public TextField terminalID;
    public TextField timeout;
    public TextField receiptPrefix;

    private DbUser dbUser;

    public ToggleSwitch enableTimer;

    private String receipt = "1";
    private HashMap<String, String> locationMap = new HashMap<>();
    private ObservableList<String> locations = FXCollections.observableArrayList();

    public BooleanProperty dirty = new SimpleBooleanProperty(false);

    public void setdbUser(DbUser dbUser) {
        this.dbUser = dbUser;
        getLocations();
        load();
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        timeout.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("\\d*?")) {
                timeout.setText(oldValue);
            }
            setDirty(true);
        });

        timeout.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                timeout.setText((timeout.getText().isEmpty()) ? "0" : timeout.getText());
            }
        });

        receiptPrefix.textProperty().addListener((observable, oldValue, newValue)
                -> {
            ticketExample.setText(receiptPrefix.getText() + "0001");
            setDirty(true);
        }
        );

        //    enableTimer.selected.addListener((arg, oldVal, newVal) -> setDirty(true));
        ObservableList<String> pos = FXCollections.observableArrayList("simple", "standard", "restaurant");
        posType.getSelectionModel().clearSelection();
        posType.setItems(pos);
        posType.getSelectionModel().select("standard");
        posType.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            setDirty(true);
        });

        posType.setStyle("-fx-font: 15px 'Tahoma';");
        terminalLocation.setStyle("-fx-font: 15px 'Tahoma';");

    }

    private void getLocations() {
        Object[] result = DbUtils.connectionTest(dbUser);
        if ((Boolean) result[0]) {
            try {
                Connection conn = (Connection) result[2];
                Statement stmt = conn.createStatement();
                String sql = "select id, name  from locations";
                ResultSet rs = stmt.executeQuery(sql);
                while (rs.next()) {
                    locationMap.put(rs.getString(2), rs.getString(1));
                    locations.add(rs.getString(2));
                }
            } catch (SQLException ex) {
                locationMap.put("Main Store", "0");
                locations.add("Main Store");
            }
        } else {
            locationMap.put("Main Store", "0");
            locations.add("Main Store");
        }
        terminalLocation.setItems(locations);
        terminalLocation.getSelectionModel().selectFirst();
        terminalLocation.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            setDirty(true);
        });
    }

    @Override
    public void load() {

        posType.getSelectionModel().select(TerminalInfo.getPosType());
        for (Map.Entry<String, String> entry : locationMap.entrySet()) {
            if (entry.getValue().equals(TerminalInfo.getLocation())) {
                terminalLocation.getSelectionModel().select(entry.getKey());
            }
        }

        timeout.setText(TerminalInfo.getTimerPeriod());
        enableTimer.setSelected(TerminalInfo.isTimerActive());

        receiptPrefix.setText(TerminalInfo.getReceiptPrefix());

        try {
            terminalID.setText(TerminalInfo.getTerminalName().equalsIgnoreCase("unknown") ? InetAddress.getLocalHost().getHostName() : TerminalInfo.getTerminalName());
        } catch (UnknownHostException ex) {
            terminalID.setText("Unknown");
        }
        terminalID.setDisable(!TerminalInfo.getTerminalName().equalsIgnoreCase("unknown"));

        dirty.setValue(false);
    }

    @Override
    public void save() {
        AppConfig.put("terminalID", terminalID.getText());
        TerminalInfo.setTerminalName(terminalID.getText());
        TerminalInfo.setPosType(posType.getValue().toString());
        TerminalInfo.setTimer(enableTimer.isSelected());
        TerminalInfo.setTimerPeriod(timeout.getText());
        TerminalInfo.setPosType(posType.getValue().toString());
        TerminalInfo.setLocation(locationMap.get(terminalLocation.getSelectionModel().getSelectedItem().toString()));
        TerminalInfo.setReceiptPrefix(receiptPrefix.getText());

        dirty.setValue(false);

    }

    @Override
    public Boolean isDirty() {
        return dirty.getValue();
    }

    @Override
    public void setDirty(Boolean value
    ) {
        dirty.setValue(value);
    }

}
