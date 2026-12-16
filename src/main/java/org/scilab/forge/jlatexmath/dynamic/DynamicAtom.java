/* DynamicAtom.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2010 DENIZET Calixte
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

package org.scilab.forge.jlatexmath.dynamic;

import org.scilab.forge.jlatexmath.Atom;
import org.scilab.forge.jlatexmath.Box;
import org.scilab.forge.jlatexmath.EmptyAtom;
import org.scilab.forge.jlatexmath.StrutBox;
import org.scilab.forge.jlatexmath.TeXEnvironment;
import org.scilab.forge.jlatexmath.TeXFormula;

/**
 * This kind of atom is used to have a dynamic content
 * which comes from an other soft such as ggb.
 * The goal is to avoid the reparsing (and the reatomization)
 * of the expression.
 */
public class DynamicAtom extends Atom {

    private static ExternalConverterFactory ecFactory;
    private ExternalConverter converter;
    private TeXFormula formula = new TeXFormula();
    private String externalCode;
    private boolean insert;
    private boolean refreshed;

    public DynamicAtom(String externalCode, String option) {
        this.externalCode = externalCode;
        if (ecFactory != null) {
            this.converter = ecFactory.getExternalConverter();
        }
        if (option != null && option.equals("i")) {
            insert = true;
        }
    }

    public static boolean hasAnExternalConverterFactory() {
        return ecFactory != null;
    }

    public static void setExternalConverterFactory(ExternalConverterFactory factory) {
        ecFactory = factory;
    }

    public boolean getInsertMode() {
        return insert;
    }

    public Atom getAtom() {
        if (!refreshed) {
            formula.setLaTeX(converter.getLaTeXString(externalCode));
            refreshed = true;
        }

        if (formula.root == null) {
            return new EmptyAtom();
        }

        return formula.root;
    }

    public Box createBox(TeXEnvironment env) {
        if (converter != null) {
            if (refreshed) {
                refreshed = false;
            } else {
                formula.setLaTeX(converter.getLaTeXString(externalCode));
            }
            if (formula.root != null) {
                return formula.root.createBox(env);
            }
        }

        return new StrutBox(0, 0, 0, 0);
    }
}
