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
import java.util.concurrent.CountDownLatch;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Task;
import javafx.event.Event;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import uk.chromis.commons.dbmanager.DbConnection;
import uk.chromis.commons.dbmanager.DbUser;
import uk.chromis.commons.dbmanager.DbUtils;
//import uk.chromis.data.user.DirtyManager;
import uk.chromis.pos.dialogs.JAlertPane;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.AltEncrypter;

/**
 * FXML Controller class
 *
 * @author John.Lewis
 */
public class TerminalDatabaseController implements Initializable, BaseController {

    public Label lblProgressMsg;

    public TextField dbServer;
    public TextField dbPort;
    public TextField dbDatabase;
    public TextField dbUserName;
    public TextField dbPassword;

    public Button btnTestDB;

    public ProgressBar pb;

    private Task doTest;
    private Object[] result;
    private final Boolean dbBuilt = true;
    private CountDownLatch latchToWaitForConnectionTest;
    private DbUser dbUser;
    private Boolean configSaved = false;

    public BooleanProperty dirty = new SimpleBooleanProperty(false);

    public void setdbUser(DbUser dbUser) {
        this.dbUser = dbUser;
        load();
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dbServer.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dbUser.setServerName(dbServer.getText());
            setDirty(true);
        });
        dbPort.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dbUser.setServerPort(dbPort.getText());
            setDirty(true);
        });
        dbDatabase.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dbUser.setDatabaseName(dbDatabase.getText());
            setDirty(true);
        });
        dbUserName.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dbUser.setUserName(dbUserName.getText());
            setDirty(true);
        });
        dbPassword.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dbUser.setUserPassword(dbPassword.getText());
            setDirty(true);
        });

    }

    //Entry for test from FXL panel
    public void doConnectionTest() {
        disableAllControls();
        doDBWork();
    }

    //Execute testing database connection
    //if createNewDB = true the test and create db is attempted  
    private void doDBWork() {
        Platform.runLater(() -> {
            pb.requestFocus();
        });

        pb.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        lblProgressMsg.setText(LocalResource.getString("msg.attemptingConnection"));
        lblProgressMsg.setTextFill(Color.web("#000000"));
        doTest = tryConnection(dbUser, true);
        new Thread(doTest).start();
        doTest.setOnCancelled((Event e) -> {
            pb.setProgress(0);
            if ((Boolean) result[0]) {
                pb.setProgress(100);
                if (!(Boolean) result[3] && result[4].equals("")) {
                    JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                            null,
                            LocalResource.getString("alert.connectionHeader"),
                            LocalResource.getString("alert.databaseNotChromis"),
                            JAlertPane.OK_OPTION, true);
                } else if ((Boolean) result[3]) {
                    JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                            null,
                            LocalResource.getString("alert.connectionHeader"),
                            LocalResource.getString("alert.databaseEmpty"),
                            JAlertPane.OK_OPTION, true);
                } else if ((Boolean) result[0]) {
                    JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                            null,
                            LocalResource.getString("alert.connectionHeader"),
                            LocalResource.getString("alert.databaseGood") + result[4],
                            JAlertPane.OK_OPTION, true);
                }
                lblProgressMsg.setText(LocalResource.getString("msg.connectionSuccessful"));
                lblProgressMsg.setTextFill(Color.web("#000000"));
                enableAllControls();

            } else {
                pb.setProgress(0);
                JAlertPane.showAlertDialog(JAlertPane.ERROR,
                        null,
                        LocalResource.getString("alert.connectionFailed"),
                        result[1].toString(),
                        JAlertPane.OK_OPTION, true);
                lblProgressMsg.setText(LocalResource.getString("msg.connectionUnsuccessful"));
                lblProgressMsg.setTextFill(Color.web("#FF0000"));
                enableAllControls();
            }
        });
    }

    public Object[] tryConnection(DbUser dbUser) {
        doTest = tryConnection(dbUser, false);
        return result;
    }

    private Task tryConnection(DbUser dbUser, Boolean dbDialog) {
        latchToWaitForConnectionTest = new CountDownLatch(1);
        if (dbDialog) {
            Platform.runLater(() -> {
                disableAllControls();
            });
        }
        return new Task() {
            @Override
            protected Void call() throws Exception {
                result = DbUtils.connectionTest(dbUser);
                if (dbDialog) {
                    doTest.cancel(true);
                }
                return null;
            }
        ;
    }

    ;
}
    
       private void disableAllControls() {
        dbServer.setDisable(true);
        dbPort.setDisable(true);
        dbDatabase.setDisable(true);
        dbUserName.setDisable(true);
        dbPassword.setDisable(true);
        btnTestDB.setDisable(true);
    }

    private void enableAllControls() {
        dbServer.setDisable(false);
        dbPort.setDisable(false);
        dbDatabase.setDisable(false);
        dbUserName.setDisable(false);
        dbPassword.setDisable(false);
        btnTestDB.setDisable(false);
    }

    @Override
    public void load() {
        dbUserName.setText(dbUser.getUserName());
        dbPassword.setText(dbUser.getUserPassword());
        dbServer.setText(dbUser.getServerName());
        dbPort.setText(dbUser.getServerPort());
        dbDatabase.setText(dbUser.getDatabaseName());
        setDirty(false);
    }

    @Override
    public void save() {
        dbUser.setDatabaseName(dbDatabase.getText());
        dbUser.setUserName(dbUserName.getText());
        dbUser.setServerName(dbServer.getText());
        dbUser.setServerPort(dbPort.getText());
        dbUser.setUserPassword(dbPassword.getText());

        if (DbConnection.getConnection(dbUser) == null) {
            JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                    null,
                    LocalResource.getString("alert.configNotSavedHeader"),
                    LocalResource.getString("alert.configNotSavedContext"),
                    JAlertPane.OK_OPTION, true);
            configSaved = false;
            return;
        }

        AltEncrypter cypher = new AltEncrypter("cypherkey" + dbUserName.getText());
        if (dbPassword.getText().equals("")) {
            AppConfig.put("database.password", "");
        } else {
            AppConfig.put("database.password", "crypt:" + cypher.encrypt(dbPassword.getText()));
        }

        AppConfig.setDatabaseServer(dbServer.getText());
        AppConfig.setDatabasePort(dbPort.getText());
        AppConfig.setDatabaseName(dbDatabase.getText());
        AppConfig.setDatabaseUser(dbUserName.getText());

        configSaved = true;
        setDirty(false);

    }

    public Boolean configSaved() {
        return configSaved;
    }

    @Override
    public Boolean isDirty() {
        return dirty.getValue();
    }

    @Override
    public void setDirty(Boolean value) {
        dirty.setValue(false);
    }

}
