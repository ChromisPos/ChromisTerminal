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
package uk.chromis.pos.dialogs;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;
import uk.chromis.pos.forms.ChromisFonts;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class WarningLogo extends JDialog {
    
    private final JPanel splashPanel = new JPanel(new MigLayout("insets 3 0 3 0", "[][]", "[]0[50:20:50]"));
    private Rectangle2D primaryScreenBounds = Screen.getPrimary().getVisualBounds();
    private final int centreX = (int) primaryScreenBounds.getWidth() / 2;
    private final int centreY = (int) primaryScreenBounds.getHeight() / 2;
    
    public WarningLogo() {
        super((Window) null);
        setModal(true);
        createPage();
        setLocation(centreX - 280, centreY - 135);
        setSize(560, 280);
        setUndecorated(true);
        add(splashPanel);
        setVisible(true);
        
    }
    
    private void createPage() {
        String currentPath = System.getProperty("user.dir");
        JLabel imageLabel = new JLabel();
        JLabel textLabel = new JLabel();
        // JLabel spinning = new JLabel();
        JButton btnExit = new JButton("Exit");
        JLabel version = new JLabel();
        imageLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/fixedimages/verchromislogo.png")));
        textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/fixedimages/runningtext.png")));
        // spinning.setIcon(new javax.swing.ImageIcon(currentPath + "/configuiration/spinning.gif"));

        version.setText("V" + LocalResource.APP_VERSION + "       ");
        version.setForeground(new Color(29, 15, 191));
        
        version.setFont(ChromisFonts.CHROMISFONTBOLD.deriveFont(16f));
        
        splashPanel.add(imageLabel, "height ::157, span, wrap");
        splashPanel.add(version, "height ::20, span, wrap, align right");
        splashPanel.add(textLabel, "width ::480 , height :45:");
        
        splashPanel.add(btnExit, "width ::200, height :40:");
        splashPanel.setBackground(Color.white);
        splashPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createRaisedBevelBorder(), BorderFactory.createLoweredBevelBorder()));
        btnExit.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.exit(0);
            }
        });
    }
    
    public void deleteSplashLogo() {
        this.setVisible(false);
        this.dispose();
    }
}
