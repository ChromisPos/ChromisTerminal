/*
**    Chromis POS  - The New Dynamic Open Source POS
**
**    This file is part of Chromis POS Version Chromis V1.00.2102.12
**    Copyright (c)2015-2025 
**    
**    Chromis and previous contributing parties (Unicenta & Openbravo)
**    http://www.chromis.co.uk
**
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

**  POS
**
 */
package uk.chromis.commons.utils;

import com.fazecast.jSerialComm.SerialPort;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;

public class TerminalInfo {

    private static final String TERMINAL = "$1308823401";
    private static final Preferences preferences;
    private static String tuid;

    static {
        // preferences = Preferences.userRoot().node("chromis");
        preferences = Preferences.systemRoot().node("chromis");
        tuid = preferences.get(TERMINAL, null);
        if (tuid == null) {
            tuid = UUID.randomUUID().toString();
            preferences.put(TERMINAL, tuid);
        }
    }

    public static String getTerminalID() {
        return tuid;
    }

    public static void setTerminalName(String posName) {
        preferences.put("posname", posName);
    }

    public static String getTerminalName() {
        return preferences.get("posname", "Unknown");
    }

    public static void enableWebCam() {
        preferences.putBoolean("webcam", true);
    }

    public static void setWebCam(Boolean value) {
        preferences.putBoolean("webcam", value);
    }

    public static Boolean isWebCamActive() {
        return preferences.getBoolean("webcam", false);
    }

    public static void setLocation(String location) {
        preferences.put("location", location);
    }

    public static String getLocation() {
        return preferences.get("location", "Not defined");
    }

    public static void setScales(String scales) {
        preferences.put("scales", scales);
    }

    public static String getScales() {
        return preferences.get("scales", "Not defined");
    }

    public static void setScalesSet2(String scales) {
        preferences.put("scalesset2", scales);
    }

    public static String getScalesSet2() {
        return preferences.get("scalesset2", "Not defined");
    }

    public static void setScanner(String scanner) {
        preferences.put("scanner", scanner);
    }

    public static String getScanner() {
        return preferences.get("scanner", "Not defined");
    }

    public static void setDisplay(String display) {
        preferences.put("display", display);
    }

    public static void enableShowImage(Boolean value) {
        preferences.putBoolean("showimage", value);
    }

    public static String getDisplay() {
        return preferences.get("display", "Not defined");
    }

    public static String getDisplayScreen() {
        return preferences.get("displayscreen", "0");
    }

    public static void setDisplayScreen(String display) {
        preferences.put("displayscreen", display);
    }

    public static void enableCustomerDisplay(Boolean display) {
        preferences.putBoolean("customerdisplay", display);
    }

    public static Boolean hasCustomerDisplay() {
        return preferences.getBoolean("customerdisplay", false);
    }

    public static Boolean showProductImage() {
        return preferences.getBoolean("showimage", false);
    }

    public static void setReceiptPrinter(String printer) {
        preferences.put("receiptprinter", printer);
    }

    public static String getReceiptPrinter() {
        return preferences.get("receiptprinter", "Not defined");
    }

    public static void setKitchenPrinter(String printer) {
        preferences.put("kitchenprinter", printer);
    }

    public static String getKitchenPrinter() {
        return preferences.get("kitchenprinter", "Not defined");
    }

    public static void setKitchenPrinter2(String printer) {
        preferences.put("kitchenprinter2", printer);
    }

    public static String getKitchenPrinter2() {
        return preferences.get("kitchenprinter2", "Not defined");
    }

    public static void setKitchenPrinter3(String printer) {
        preferences.put("kitchenprinter3", printer);
    }

    public static String getKitchenPrinter3() {
        return preferences.get("kitchenprinter3", "Not defined");
    }

    public static void setBarPrinter(String printer) {
        preferences.put("barprinter", printer);
    }

    public static String getBarPrinter() {
        return preferences.get("barprinter", "Not defined");
    }

    public static void setBarPrinter2(String printer) {
        preferences.put("barprinter2", printer);
    }

    public static String getBarPrinter2() {
        return preferences.get("barprinter2", "Not defined");
    }

    public static void setRemotePrinter(String printer) {
        preferences.put("remoteprinter", printer);
    }

    public static String getRemotePrinter() {
        return preferences.get("remoteprinter", "Not defined");
    }

    public static void setRemotePrinter2(String printer) {
        preferences.put("remoteprinter2", printer);
    }

    public static String getRemotePrinter2() {
        return preferences.get("remoteprinter2", "Not defined");
    }

    public static void setRemotePrinter3(String printer) {
        preferences.put("remoteprinter3", printer);
    }

    public static String getRemotePrinter3() {
        return preferences.get("remoteprinter3", "Not defined");
    }

    public static void setRemotePrinter4(String printer) {
        preferences.put("remoteprinter4", printer);
    }

    public static String getRemotePrinter4() {
        return preferences.get("remoteprinter4", "Not defined");
    }

    public static void setRemotePrinter5(String printer) {
        preferences.put("remoteprinter5", printer);
    }

    public static String getRemotePrinter5() {
        return preferences.get("remoteprinter5", "Not defined");
    }

    //routines added ready for naming refactor
    public static void setPrinter1(String printer) {
        preferences.put("printer1", printer);
    }

    public static String getPrinter1() {
        return preferences.get("printer1", "Not defined");
    }

    public static void setPrinter2(String printer) {
        preferences.put("printer2", printer);
    }

    public static String getPrinter2() {
        return preferences.get("printer2", "Not defined");
    }

    public static void setPrinter3(String printer) {
        preferences.put("printer3", printer);
    }

    public static String getPrinter3() {
        return preferences.get("printer3", "Not defined");
    }

    public static void setPrinter4(String printer) {
        preferences.put("printer4", printer);
    }

    public static String getPrinter4() {
        return preferences.get("printer4", "Not defined");
    }

    public static void setPrinter5(String printer) {
        preferences.put("printer5", printer);
    }

    public static String getPrinter5() {
        return preferences.get("printer5", "Not defined");
    }

    public static void setPrinter6(String printer) {
        preferences.put("printer6", printer);
    }

    public static String getPrinter6() {
        return preferences.get("printer6", "Not defined");
    }

    public static void setPrinter7(String printer) {
        preferences.put("printer7", printer);
    }

    public static String getPrinter7() {
        return preferences.get("printer1", "Not defined");
    }

    public static void setPrinter8(String printer) {
        preferences.put("printer8", printer);
    }

    public static String getPrinter8() {
        return preferences.get("printer8", "Not defined");
    }

    public static void setPrinter9(String printer) {
        preferences.put("printer9", printer);
    }

    public static String getPrinter9() {
        return preferences.get("printer9", "Not defined");
    }

    public static void setPrinter10(String printer) {
        preferences.put("printer10", printer);
    }

    public static String getPrinter10() {
        return preferences.get("printer10", "Not defined");
    }

    public static void setPosType(String posType) {
        preferences.put("postype", posType);
    }

    public static String getPosType() {
        return preferences.get("postype", "standard");
    }

    public static void enableTimer() {
        preferences.putBoolean("timer", true);
    }

    public static void setTimer(Boolean value) {
        preferences.putBoolean("timer", value);
    }

    public static Boolean isTimerActive() {
        return preferences.getBoolean("timer", false);
    }

    public static void setTimerPeriod(String period) {
        preferences.put("timerperiod", period);
    }

    public static String getTimerPeriod() {
        return preferences.get("timerperiod", "0");
    }

    public static String getReceiptPrefix() {
        return preferences.get("prefix", "");
    }

    public static void setReceiptPrefix(String prefix) {
        preferences.put("prefix", prefix);
    }

    public static void enableSlideShow(Boolean enabled) {
        preferences.putBoolean("slideshow", enabled);
    }

    public static Boolean runSlideShow() {
        return preferences.getBoolean("slideshow", false);
    }

    public static void setSlideDuration(int period) {
        preferences.putInt("slideduration", period);
    }

    public static int getSlideDuration() {
        return preferences.getInt("slideduration", 5);
    }

    public static void setSlideShowPath(String path) {
        preferences.put("slidepath", path);
    }

    public static String getSlidePath() {
        return preferences.get("slidepath", "");
    }

    public static Boolean randomImages() {
        return preferences.getBoolean("randomization", false);
    }

    public static void enableRandomization(Boolean value) {
        preferences.putBoolean("randomization", value);
    }

    public static List<String> getFreePorts(Object excludePort) {
        List<String> portSourceList = Arrays.stream(SerialPort.getCommPorts())
                .map(SerialPort::getSystemPortName)
                .collect(Collectors.toList());

        List<String> portTargetList = Arrays.stream(SerialPort.getCommPorts())
                .map(SerialPort::getSystemPortName)
                .collect(Collectors.toList());

        if (excludePort == null) {
            excludePort = "";
        }
        for (String s : portSourceList) {
            // if (!s.equalsIgnoreCase((String) excludePort)) {
            if (getReceiptPrinter().contains(s)) {
                portTargetList.remove(s);
            }
            if (getKitchenPrinter().contains(s)) {
                portTargetList.remove(s);
            }
            if (getKitchenPrinter2().contains(s)) {
                portTargetList.remove(s);
            }
            if (getBarPrinter().contains(s)) {
                portTargetList.remove(s);
            }
            if (getScales().contains(s)) {
                portTargetList.remove(s);
            }
            if (getScanner().contains(s)) {
                portTargetList.remove(s);
            }
            if (getDisplay().contains(s)) {
                portTargetList.remove(s);
            }
            // }
        }
        return portTargetList;
    }
}
