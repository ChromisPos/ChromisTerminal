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

import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.controlsfx.control.ToggleSwitch;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;

/**
 * FXML Controller class
 *
 * @author John.Lewis
 */
public class OtherDevicesPanelController implements Initializable, BaseController {

    public Button btnDisplay;
    public Button btnScales;
    public Button btnScanner;
    public Button btnPath;
    public Button btnIdentify;

    public TextField txtDisplay;
    public TextField txtScales;
    public TextField txtScanner;
    public TextField txtSlideShowPath;

    public Label lblShowLines;
    public Label lblShowProduct;
    public Label lblShowScreen;
    public Label lblSlideShow;
    public Label lblSlideShowPath;
    public Label lblDisplayTime;
    public Label lblRandomization;

    public Spinner screenId;
    public Spinner displayDuration;

    public ToggleSwitch enableWebcam;
    public ToggleSwitch showTicketLines;
    public ToggleSwitch showProductImage;
    public ToggleSwitch enableSlideShow;
    public ToggleSwitch randomizeImages;

    private File slidePath;

    private GraphicsDevice[] screens;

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

        ImageView imageView = new ImageView(getClass().getResource("/uk/chromis/fixedimages/fileopen.png").toExternalForm());
        imageView.setFitHeight(18);
        imageView.setFitWidth(18);
        btnPath.setGraphic(imageView);

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        screens = ge.getScreenDevices();

        SpinnerValueFactory.IntegerSpinnerValueFactory screenIDFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, screens.length - 1, 0);
        screenId.setValueFactory(screenIDFactory);
        screenId.setEditable(true);
        screenId.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                screenId.increment(0);
            }
        });

        SpinnerValueFactory.IntegerSpinnerValueFactory durationFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 5);
        displayDuration.setValueFactory(durationFactory);
        displayDuration.setEditable(true);
        displayDuration.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                displayDuration.increment(0);
            }
        });

        btnDisplay.setOnAction(e -> displayConfig(txtDisplay));
        btnScales.setOnAction(e -> scaleConfig(txtScales));
        btnScanner.setOnAction(e -> scannerConfig(txtScanner));

        load();
    }

    public void identifyScreen() {

        List<Stage> screenList = new ArrayList<>();
        for (GraphicsDevice screen : screens) {
            String id = screen.getIDstring().replace("\\Display", "");

            Stage newWindow = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/config/identity.fxml"));
            try {
                newWindow.setScene(new Scene(loader.load(), 200, 200));
                IdentityController panelControl = loader.getController();
                panelControl.setIdentity(id);
                newWindow.setX(screen.getDefaultConfiguration().getBounds().getX() + 10);
                newWindow.setY(10);
                screenList.add(newWindow);
                newWindow.initStyle(StageStyle.UNDECORATED);
                newWindow.show();
            } catch (IOException ex) {
                Logger.getLogger(OtherDevicesPanelController.class.getName()).log(Level.SEVERE, null, ex);
            }

        }

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> {
                    for (Stage stage : screenList) {
                        stage.close();
                    }
                });
            } catch (InterruptedException ex) {

            }
        });
        thread.start();

    }

    private void scaleConfig(TextField txtField) {
        ConfigureScalesController config = new ConfigureScalesController();
        config.setSelected(txtField.getText());
        showConfig2(config, new FXMLLoader(getClass().getResource("/uk/chromis/config/ConfigureScales.fxml"), LocalResource.resources));
        if (config.getParameter() != null) {
            txtField.setText(config.getParameter());
            setDirty(true);
        }
    }

    private void scannerConfig(TextField txtField) {
        ConfigureScannerController config = new ConfigureScannerController();
        config.setSelected(txtField.getText());
        showConfig2(config, new FXMLLoader(getClass().getResource("/uk/chromis/config/ConfigureScanner.fxml"), LocalResource.resources));
        if (config.getParameter() != null) {
            txtField.setText(config.getParameter());
            setDirty(true);
        }
    }

    private void showFields() {
        switch (txtDisplay.getText()) {
            case "window":
                lblShowLines.setVisible(true);
                showTicketLines.setVisible(true);
                lblShowProduct.setVisible(true);
                showProductImage.setVisible(true);
                lblShowScreen.setVisible(false);
                screenId.setVisible(false);
                lblDisplayTime.setVisible(false);
                displayDuration.setVisible(false);
                lblSlideShow.setVisible(false);
                enableSlideShow.setVisible(false);
                lblSlideShowPath.setVisible(false);
                txtSlideShowPath.setVisible(false);
                btnPath.setVisible(false);
                randomizeImages.setVisible(false);
                lblRandomization.setVisible(false);
                btnIdentify.setVisible(false);
                break;
            case "dual screen":
                lblShowLines.setVisible(true);
                showTicketLines.setVisible(true);
                lblShowProduct.setVisible(true);
                showProductImage.setVisible(true);
                //hide until later release
                lblShowScreen.setVisible(false);
                screenId.setVisible(false);
                lblDisplayTime.setVisible(false);
                displayDuration.setVisible(false);
                lblSlideShow.setVisible(false);
                enableSlideShow.setVisible(false);
                lblSlideShowPath.setVisible(false);
                txtSlideShowPath.setVisible(false);
                btnPath.setVisible(false);
                randomizeImages.setVisible(false);
                lblRandomization.setVisible(false);
                btnIdentify.setVisible(false);
                break;
            default:
                lblShowLines.setVisible(false);
                showTicketLines.setVisible(false);
                lblShowProduct.setVisible(false);
                showProductImage.setVisible(false);
                lblShowScreen.setVisible(false);
                screenId.setVisible(false);
                lblDisplayTime.setVisible(false);
                displayDuration.setVisible(false);
                lblSlideShow.setVisible(false);
                enableSlideShow.setVisible(false);
                lblSlideShowPath.setVisible(false);
                txtSlideShowPath.setVisible(false);
                btnPath.setVisible(false);
                randomizeImages.setVisible(false);
                lblRandomization.setVisible(false);
                btnIdentify.setVisible(false);
                break;
        }
    }

    public void selectSlideShowPath() {
        Stage stage = (Stage) btnDisplay.getScene().getWindow();
        DirectoryChooser directoryChooser = new DirectoryChooser();
        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory == null) {
            txtSlideShowPath.setText("");
        } else {
            txtSlideShowPath.setText(selectedDirectory.getAbsolutePath());
        }
        setDirty(true);
    }

    private void displayConfig(TextField txtField) {
        ConfigureDisplayController config = new ConfigureDisplayController();
        config.setSelected(txtField.getText());
        showConfig2(config, new FXMLLoader(getClass().getResource("/uk/chromis/config/ConfigureDisplay.fxml"), LocalResource.resources));
        if (config.getParameter() != null) {
            txtField.setText(config.getParameter());
            showFields();
            setDirty(true);
        }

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

    private void showConfig2(Object controller, FXMLLoader loader) {
        Stage popUpStage = new Stage();
        try {
            loader.setController(controller);
            Parent connectRoot = loader.load();
            Scene scene = new Scene(connectRoot, 550, 180);
            scene.getStylesheets().add(cssResource);
            popUpStage.setScene(scene);
        } catch (IOException ex) {
            System.out.println("Log error for bad scene - Configure Error");
            System.exit(1);
        }

        Stage stage = (Stage) btnDisplay.getScene().getWindow();
        popUpStage.initOwner(stage);
        popUpStage.setX(stage.getX() + 187);
        popUpStage.setY(stage.getY() + 120);
        popUpStage.initModality(Modality.WINDOW_MODAL);
        popUpStage.initStyle(StageStyle.TRANSPARENT);
        popUpStage.showAndWait();
    }

    @Override
    public void load() {
        enableWebcam.setSelected(TerminalInfo.isWebCamActive());
        showTicketLines.setSelected(TerminalInfo.hasCustomerDisplay());
        showProductImage.setSelected(TerminalInfo.showProductImage());

        txtDisplay.setText(TerminalInfo.getDisplay());
        txtScales.setText(TerminalInfo.getScales());
        txtScanner.setText(TerminalInfo.getScanner());

        showTicketLines.setSelected(TerminalInfo.hasCustomerDisplay());
        showProductImage.setSelected(TerminalInfo.showProductImage());
        screenId.getValueFactory().setValue(Integer.valueOf(TerminalInfo.getDisplayScreen()));
        displayDuration.getValueFactory().setValue(TerminalInfo.getSlideDuration());
        enableSlideShow.setSelected(TerminalInfo.runSlideShow());
        randomizeImages.setSelected(TerminalInfo.randomImages());
        txtSlideShowPath.setText(TerminalInfo.getSlidePath());

        showFields();

        dirty.setValue(false);
    }

    @Override
    public void save() {
        TerminalInfo.setWebCam(enableWebcam.isSelected());
        TerminalInfo.setScales(txtScales.getText());
        TerminalInfo.setScanner(txtScanner.getText());
        TerminalInfo.setDisplay(txtDisplay.getText());

        TerminalInfo.enableCustomerDisplay(showTicketLines.isSelected());
        TerminalInfo.enableShowImage(showProductImage.isSelected());
        TerminalInfo.setDisplayScreen(screenId.getValue().toString());
        TerminalInfo.setSlideDuration((int) displayDuration.getValue());
        TerminalInfo.enableSlideShow(enableSlideShow.isSelected());
        TerminalInfo.enableRandomization(randomizeImages.isSelected());
        TerminalInfo.setSlideShowPath(txtSlideShowPath.getText());

        dirty.setValue(false);

    }

    @Override
    public Boolean isDirty() {
        return dirty.getValue();
    }

    @Override
    public void setDirty(Boolean value) {
        dirty.setValue(value);
    }

}
