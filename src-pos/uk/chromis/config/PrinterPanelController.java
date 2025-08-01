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

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;

/**
 * FXML Controller class
 *
 * @author John.Lewis
 */
public class PrinterPanelController implements Initializable, BaseController {

    public Button btnReceiptPtr;
    public Button btnPrinter1;
    public Button btnPrinter2;
    public Button btnPrinter3;
    public Button btnPrinter4;
    public Button btnPrinter5;
    public Button btnPrinter6;
    public Button btnPrinter7;
    public Button btnPrinter8;
    public Button btnPrinter9;
    public Button btnPrinter10;

    public TextField txtReceiptPtr;
    public TextField txtPrinter1;
    public TextField txtPrinter2;
    public TextField txtPrinter3;
    public TextField txtPrinter4;
    public TextField txtPrinter5;
    public TextField txtPrinter6;
    public TextField txtPrinter7;
    public TextField txtPrinter8;
    public TextField txtPrinter9;
    public TextField txtPrinter10;

   private String cssResource;

    public BooleanProperty dirty = new SimpleBooleanProperty(false);

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        try {
            cssResource = Paths.get(System.getProperty("user.dir") + "/cssStyles/chromissetup.css").toUri().toURL().toExternalForm();
        } catch (MalformedURLException ex) {
            Logger.getLogger(TerminalDatabaseController.class.getName()).log(Level.SEVERE, null, ex);
        }

        btnReceiptPtr.setOnAction(e -> printerConfig("receiptPrinter", txtReceiptPtr));
        btnPrinter1.setOnAction(e -> printerConfig("Printer1", txtPrinter1));
        btnPrinter2.setOnAction(e -> printerConfig("Printer2", txtPrinter2));
        btnPrinter3.setOnAction(e -> printerConfig("Printer3", txtPrinter3));
        btnPrinter4.setOnAction(e -> printerConfig("Printer4", txtPrinter4));
        btnPrinter5.setOnAction(e -> printerConfig("Printer5", txtPrinter5));
        btnPrinter6.setOnAction(e -> printerConfig("Printer6", txtPrinter6));
        btnPrinter7.setOnAction(e -> printerConfig("Printer7", txtPrinter7));
        btnPrinter8.setOnAction(e -> printerConfig("Printer8", txtPrinter8));
        btnPrinter9.setOnAction(e -> printerConfig("Printer9", txtPrinter9));
        btnPrinter10.setOnAction(e -> printerConfig("Printer10", txtPrinter10));

        load();
    }

    private void printerConfig(String ptr, TextField txtField) {
        ConfigurePrinterController config = new ConfigurePrinterController();      
        config.setPrinter(ptr);
        config.setSelected(txtField.getText());
        showConfig2(config, new FXMLLoader(getClass().getResource("/uk/chromis/config/ConfigurePrinter.fxml"), LocalResource.resources));
        if (config.getParameter() != null) {
            txtField.setText(config.getParameter());
            setDirty(true);
        }
    }

    private void showConfig2(Object controller, FXMLLoader loader) {
        Stage popUpStage = new Stage();
        try {
            loader.setController(controller);
            Parent connectRoot = loader.load();
            Scene scene = new Scene(connectRoot, 580, 180);
            scene.getStylesheets().add(cssResource);
            popUpStage.setScene(scene);
        } catch (IOException ex) {
            System.out.println("Log error for bad scene - Configure Error");
            System.exit(1);
        }

        Stage stage = (Stage) btnReceiptPtr.getScene().getWindow();
        popUpStage.initOwner(stage);
        popUpStage.setX(stage.getX() + 187);
        popUpStage.setY(stage.getY() + 120);
        popUpStage.initModality(Modality.WINDOW_MODAL);
        popUpStage.initStyle(StageStyle.TRANSPARENT);
        // stage.setOpacity(0.8);
        popUpStage.showAndWait();
    }

    private String getParameters(String param) {
        String par[] = AppConfig.getParameters(param);
        if (par.length == 0) {
            return "";
        }
        StringBuilder tmp = new StringBuilder();
        for (String s : par) {
            tmp.append(s);
            tmp.append(",");
        }
        return tmp.replace(tmp.length() - 1, tmp.length(), "").toString();
    }

    @Override
    public void load() {
        txtReceiptPtr.setText(TerminalInfo.getReceiptPrinter());
        txtPrinter1.setText(TerminalInfo.getKitchenPrinter());
        txtPrinter2.setText(TerminalInfo.getKitchenPrinter2());
        txtPrinter3.setText(TerminalInfo.getKitchenPrinter3());
        txtPrinter4.setText(TerminalInfo.getBarPrinter());
        txtPrinter5.setText(TerminalInfo.getBarPrinter2());
        txtPrinter6.setText(TerminalInfo.getRemotePrinter());
        txtPrinter7.setText(TerminalInfo.getRemotePrinter2());
        txtPrinter8.setText(TerminalInfo.getRemotePrinter3());
        txtPrinter9.setText(TerminalInfo.getRemotePrinter4());
        txtPrinter10.setText(TerminalInfo.getRemotePrinter5());

        dirty.setValue(false);
    }

    @Override
    public void save() {
        TerminalInfo.setReceiptPrinter(txtReceiptPtr.getText());
        TerminalInfo.setKitchenPrinter(txtPrinter1.getText());
        TerminalInfo.setKitchenPrinter2(txtPrinter2.getText());
        TerminalInfo.setKitchenPrinter3(txtPrinter3.getText());
        TerminalInfo.setBarPrinter(txtPrinter4.getText());
        TerminalInfo.setBarPrinter2(txtPrinter5.getText());
        TerminalInfo.setRemotePrinter(txtPrinter6.getText());
        TerminalInfo.setRemotePrinter2(txtPrinter7.getText());
        TerminalInfo.setRemotePrinter3(txtPrinter8.getText());
        TerminalInfo.setRemotePrinter4(txtPrinter9.getText());
        TerminalInfo.setRemotePrinter5(txtPrinter10.getText());

        //new saves added ready for future switch off of old naming convention        
        TerminalInfo.setPrinter1(txtPrinter1.getText());
        TerminalInfo.setPrinter2(txtPrinter2.getText());
        TerminalInfo.setPrinter3(txtPrinter3.getText());
        TerminalInfo.setPrinter4(txtPrinter4.getText());
        TerminalInfo.setPrinter5(txtPrinter5.getText());
        TerminalInfo.setPrinter6(txtPrinter6.getText());
        TerminalInfo.setPrinter7(txtPrinter7.getText());
        TerminalInfo.setPrinter8(txtPrinter8.getText());
        TerminalInfo.setPrinter9(txtPrinter9.getText());
        TerminalInfo.setPrinter10(txtPrinter10.getText());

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
