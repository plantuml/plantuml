/* MacroInfo.java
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

import java.util.HashMap;

/**
 * A command of the formulas: its number of arguments, and what it does. The
 * predefined commands are {@link PredefMacroInfo}, which override {@link #invoke};
 * the commands that a formula defines ({@code \newcommand}) have a
 * {@link MacroHandler}. There is no reflection ({@code Method.invoke}): it does
 * not work in the TeaVM C build.
 */
public class MacroInfo {

    /** What a command defined by a formula does. */
    public interface MacroHandler {
        Object invoke(TeXParser tp, String[] args) throws ParseException;
    }

    public static HashMap<String, MacroInfo> Commands = new HashMap<String, MacroInfo>(300);

    private final MacroHandler handler;
    public int nbArgs;
    public boolean hasOptions = false;
    public int posOpts;

    public MacroInfo(MacroHandler handler, int nbArgs) {
        this.handler = handler;
        this.nbArgs = nbArgs;
    }

    public MacroInfo(MacroHandler handler, int nbArgs, int posOpts) {
        this(handler, nbArgs);
        this.hasOptions = true;
        this.posOpts = posOpts;
    }

    public MacroInfo(int nbArgs, int posOpts) {
        this(null, nbArgs, posOpts);
    }

    public MacroInfo(int nbArgs) {
        this(null, nbArgs);
    }

    public Object invoke(final TeXParser tp, final String[] args) throws ParseException {
        if (handler == null) {
            throw new ParseException("Problem with command " + args[0] + " at position " + tp.getLine() + ":" + tp.getCol() + "\n");
        }
        try {
            return handler.invoke(tp, args);
        } catch (ParseException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ParseException("Problem with command " + args[0] + " at position " + tp.getLine() + ":" + tp.getCol() + "\n" + e.getMessage());
        }
    }
}
