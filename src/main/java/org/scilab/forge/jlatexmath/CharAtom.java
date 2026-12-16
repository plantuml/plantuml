/* CharAtom.java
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
 * An atom representing exactly one alphanumeric character and the text style in which
 * it should be drawn.
 */
public class CharAtom extends CharSymbol {

    // alphanumeric character
    private final char c;

    // text style (null means the default text style)
    private String textStyle;
    private boolean mathMode;

    /**
     * Creates a CharAtom that will represent the given character in the given text style.
     * Null for the text style means the default text style.
     *
     * @param c the alphanumeric character
     * @param textStyle the text style in which the character should be drawn
     */
    public CharAtom(char c, String textStyle, boolean mathMode) {
        this.c = c;
        this.textStyle = textStyle;
        this.mathMode = mathMode;
    }

    public CharAtom(char c, String textStyle) {
        this(c, textStyle, false);
    }

    public boolean isMathMode() {
        return mathMode;
    }

    public Box createBox(TeXEnvironment env) {
        if (textStyle == null) {
            String ts = env.getTextStyle();
            if (ts != null) {
                textStyle = ts;
            }
        }
        boolean smallCap = env.getSmallCap();
        Char ch = getChar(env.getTeXFont(), env.getStyle(), smallCap);
        Box box = new CharBox(ch);
        if (smallCap && Character.isLowerCase(c)) {
            // We have a small capital
            box = new ScaleBox(box, 0.8f, 0.8f);
        }

        return box;
    }

    public char getCharacter() {
        return c;
    }

    /*
     * Get the Char-object representing this character ("c") in the right text style
     */
    private Char getChar(TeXFont tf, int style, boolean smallCap) {
        char chr = c;
        if (smallCap) {
            if (Character.isLowerCase(c)) {
                chr = Character.toUpperCase(c);
            }
        }
        if (textStyle == null) {
            return tf.getDefaultChar(chr, style);
        } else {
            return tf.getChar(chr, textStyle, style);
        }
    }

    public CharFont getCharFont(TeXFont tf) {
        return getChar(tf, TeXConstants.STYLE_DISPLAY, false).getCharFont();
    }

    public String toString() {
        return "CharAtom: \'" + c + "\'";
    }
}
