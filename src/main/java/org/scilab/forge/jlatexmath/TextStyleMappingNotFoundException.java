/* TextStyleMappingNotFoundException.java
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

/**
 * Signals a missing text style mapping.
 *
 * @author Kurt Vermeulen
 */
public class TextStyleMappingNotFoundException extends JMathTeXException {

    private static final long serialVersionUID = 4887043712790844966L;

    protected TextStyleMappingNotFoundException(String styleName) {
        super("No mapping found for the text style '" + styleName + "'! "
              + "Insert a <" + DefaultTeXFontParser.STYLE_MAPPING_EL
              + ">-element in '" + DefaultTeXFontParser.RESOURCE_NAME + "'.");
    }
}
