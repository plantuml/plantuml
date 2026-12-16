/* GreekRegistration.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2009 DENIZET Calixte
 *
 * SPDX-License-Identifier: GPL-2.0-or-later OR MIT
 *
 * This program is dual-licensed: you can redistribute it and/or modify it
 * under the terms of either
 *
 *   a) the GNU General Public License as published by the Free Software
 *      Foundation; either version 2 of the License, or (at your option)
 *      any later version (see the LICENSE and COPYING files); or
 *
 *   b) the MIT License (see the LICENSE-MIT file).
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; see the license you have chosen for details.
 *
 */

package org.scilab.forge.jlatexmath.greek;

import org.scilab.forge.jlatexmath.AlphabetRegistration;
import org.scilab.forge.jlatexmath.TeXUnicodeBlock;

public class GreekRegistration implements AlphabetRegistration {

    public GreekRegistration() {
    }

    public TeXUnicodeBlock[] getUnicodeBlock() {
        return new TeXUnicodeBlock[] {TeXUnicodeBlock.GREEK, TeXUnicodeBlock.GREEK_EXTENDED};
    }

    public Object getPackage() {
        return this;
    }

    public String getTeXFontFileName() {
        return "fonts/language_greek.xml";
    }
}
