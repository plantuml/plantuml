/* TeXSymbolParser.java
 * =========================================================================
 * This file is originally part of the JMathTeX Library - http://jmathtex.sourceforge.net
 *
 * Copyright (C) 2004-2007 Universiteit Gent
 * Copyright (C) 2009 DENIZET Calixte
 *
 * SPDX-License-Identifier: GPL-2.0-or-later WITH Classpath-exception-2.0 OR MIT
 *
 * This program is dual-licensed: you can redistribute it and/or modify it
 * under the terms of either
 *
 *   a) the GNU General Public License as published by the Free Software
 *      Foundation; either version 2 of the License, or (at your option)
 *      any later version, with the Classpath exception (see the LICENSE
 *      and COPYING files); or
 *
 *   b) the MIT License (see the LICENSE-MIT file).
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; see the license you have chosen for details.
 *
 */

package org.scilab.forge.jlatexmath;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;



/**
 * Parses TeX symbol definitions from an XML-file.
 */
public class TeXSymbolParser {

    public static final String RESOURCE_NAME = "TeXSymbols.xml",
                               DELIMITER_ATTR = "del", TYPE_ATTR = "type";

    private static Map<String,Integer> typeMappings = new HashMap<String,Integer>();

    private XmlElement root;

    public TeXSymbolParser() throws ResourceParseException {
        this(TeXResources.open(TeXSymbolParser.class, RESOURCE_NAME), RESOURCE_NAME);
    }

    public TeXSymbolParser(InputStream file, String name) throws ResourceParseException {
        try {
            root = XmlReader.parse(file);
            // set possible valid symbol type mappings
            setTypeMappings();
        } catch (Exception e) { // JDOMException or IOException
            throw new XMLResourceParseException(name, e);
        }
    }

    public Map<String,SymbolAtom> readSymbols() throws ResourceParseException {
        Map<String,SymbolAtom> res = new HashMap<String,SymbolAtom>();
        // iterate all "symbol"-elements
        XmlNodeList list = root.getElementsByTagName("Symbol");
        for (int i = 0; i < list.getLength(); i++) {
            XmlElement symbol = (XmlElement)list.item(i);
            // retrieve and check required attributes
            String name = getAttrValueAndCheckIfNotNull("name", symbol), type = getAttrValueAndCheckIfNotNull(
                              TYPE_ATTR, symbol);
            // retrieve optional attribute
            String del = symbol.getAttribute(DELIMITER_ATTR);
            boolean isDelimiter = (del != null && del.equals("true"));
            // check if type is known
            Object typeVal = typeMappings.get(type);
            if (typeVal == null) // unknown type
                throw new XMLResourceParseException(RESOURCE_NAME, "Symbol",
                                                    "type", "has an unknown value '" + type + "'!");
            // add symbol to the hash table
            res.put(name, new SymbolAtom(name, ((Integer) typeVal).intValue(),
                                         isDelimiter));
        }
        return res;
    }

    private void setTypeMappings() {
        typeMappings.put("ord", TeXConstants.TYPE_ORDINARY);
        typeMappings.put("op", TeXConstants.TYPE_BIG_OPERATOR);
        typeMappings.put("bin", TeXConstants.TYPE_BINARY_OPERATOR);
        typeMappings.put("rel", TeXConstants.TYPE_RELATION);
        typeMappings.put("open", TeXConstants.TYPE_OPENING);
        typeMappings.put("close", TeXConstants.TYPE_CLOSING);
        typeMappings.put("punct", TeXConstants.TYPE_PUNCTUATION);
        typeMappings.put("acc", TeXConstants.TYPE_ACCENT);
    }

    private static String getAttrValueAndCheckIfNotNull(String attrName,
            XmlElement element) throws ResourceParseException {
        String attrValue = element.getAttribute(attrName);
        if (attrValue.equals(""))
            throw new XMLResourceParseException(RESOURCE_NAME, element.getTagName(),
                                                attrName, null);
        return attrValue;
    }
}
