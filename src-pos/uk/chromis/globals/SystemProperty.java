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
**    Chromis Setup
 */
package uk.chromis.globals;

import java.awt.Image;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.Datas;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SerializerReadString;
import uk.chromis.data.loader.SerializerWriteBasic;
import uk.chromis.data.loader.SerializerWriteString;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.StaticSentence;
import uk.chromis.pos.util.SessionFactory;

/**
 *
 * @author John
 */
public class SystemProperty {

    private static Object m_result;
    private static Image m_image;
    private static Session session;
    private static Boolean tabFound = false;



    public static final String USERCOUNTRY;
    public static final String USERLANGUAGE;

    static {

        session = SessionFactory.getInstance().getSession();

        USERCOUNTRY = getString("USERCOUNTRY");
        USERLANGUAGE = getString("USERLANGUAGE");

    }
    

    private static String getString(String constant) {
        try {
            m_result = new PreparedSentence(session,
                    "select uservalue from systemproperties where constant = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find(constant);
        } catch (BasicException e) {
            if (tabFound) {
                System.out.println("Error in Constant read string!! ");
            }
        }
        return (m_result == null ? "" : (String) m_result);
    }

    public static void updatePropertyValueByConstant(String constant, String value) {
        try {
            new StaticSentence(session, "update systemproperties set uservalue = ? where constant = ? ", new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING
            })).exec(value, constant);
        } catch (BasicException ex) {
            System.out.println("Update error !!");
        }
    }

    public static void updatePropertySetToNull(String constant) {
        try {
            new StaticSentence(session, "update systemproperties set uservalue = null where constant = ? ",
                    SerializerWriteString.INSTANCE
            ).exec(constant);
        } catch (BasicException ex) {
            System.out.println("Update error !!");
        }
    }

}
