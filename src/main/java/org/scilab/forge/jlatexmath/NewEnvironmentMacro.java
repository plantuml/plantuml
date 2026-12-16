/* NewEnvironmentMacro.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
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

public class NewEnvironmentMacro extends NewCommandMacro {

    public NewEnvironmentMacro() {
    }

    public static void addNewEnvironment(String name, String begdef, String enddef, int nbArgs) throws ParseException {
        //if (macrocode.get(name + "@env") != null)
        //throw new ParseException("Environment " + name + " already exists ! Use renewenvironment instead ...");
        addNewCommand(name + "@env", begdef + " #" + (nbArgs + 1) + " " + enddef, nbArgs + 1);
    }

    public static void addReNewEnvironment(String name, String begdef, String enddef, int nbArgs) throws ParseException {
        if (macrocode.get(name + "@env") == null)
            throw new ParseException("Environment " + name + "is not defined ! Use newenvironment instead ...");
        addReNewCommand(name + "@env", begdef + " #" + (nbArgs + 1) + " " + enddef, nbArgs + 1);
    }
}
