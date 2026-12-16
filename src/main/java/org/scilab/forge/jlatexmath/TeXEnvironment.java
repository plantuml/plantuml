/* TeXEnvironment.java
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

/* Modified by Calixte Denizet */

package org.scilab.forge.jlatexmath;


/**
 * Contains the used TeXFont-object, color settings and the current style in which a
 * formula must be drawn. It's used in the createBox-methods. Contains methods that
 * apply the style changing rules for subformula's.
 */
public class TeXEnvironment {

    // colors
    private TeXColor background = null, color = null;

    // current style
    private int style = TeXConstants.STYLE_DISPLAY;

    // TeXFont used
    private TeXFont tf;

    // last used font
    private int lastFontId = TeXFont.NO_FONT;

    private float textwidth = Float.POSITIVE_INFINITY;

    private String textStyle;
    private boolean smallCap;
    private float scaleFactor = 1;
    private int interlineUnit;
    private float interline;
    private TeXTextMeasurer textMeasurer;

    public boolean isColored = false;

    public TeXEnvironment(int style, TeXFont tf) {
        this(style, tf, null, null);
    }

    public TeXEnvironment(int style, TeXFont tf, int widthUnit, float textwidth) {
        this(style, tf, null, null);
        this.textwidth = textwidth * SpaceAtom.getFactor(widthUnit, this);
    }

    private TeXEnvironment(int style, TeXFont tf, TeXColor bg, TeXColor c) {
        this.style = style;
        this.tf = tf;
        background = bg;
        color = c;
        setInterline(TeXConstants.UNIT_EX, 1f);
    }

    private TeXEnvironment(int style, float scaleFactor, TeXFont tf, TeXColor bg, TeXColor c, String textStyle, boolean smallCap) {
        this.style = style;
        this.scaleFactor = scaleFactor;
        this.tf = tf;
        this.textStyle = textStyle;
        this.smallCap = smallCap;
        background = bg;
        color = c;
        setInterline(TeXConstants.UNIT_EX, 1f);
    }

    /** The measure of the text that has no TeX glyph, or null (a rough estimate is used). */
    public TeXTextMeasurer getTextMeasurer() {
        return textMeasurer;
    }

    public void setTextMeasurer(TeXTextMeasurer textMeasurer) {
        this.textMeasurer = textMeasurer;
    }

    public void setInterline(int unit, float len) {
        this.interline = len;
        this.interlineUnit = unit;
    }

    public float getInterline() {
        return interline * SpaceAtom.getFactor(interlineUnit, this);
    }

    public float getTextwidth() {
        return textwidth;
    }

    public void setScaleFactor(float f) {
        scaleFactor = f;
    }

    public float getScaleFactor() {
        return scaleFactor;
    }

    protected TeXEnvironment copy() {
        TeXEnvironment te = new TeXEnvironment(style, scaleFactor, tf, background, color, textStyle, smallCap);
        te.textMeasurer = textMeasurer;
        return te;
    }

    protected TeXEnvironment copy(TeXFont tf) {
        TeXEnvironment te = new TeXEnvironment(style, scaleFactor, tf, background, color, textStyle, smallCap);
        te.textMeasurer = textMeasurer;
        te.textwidth = textwidth;
        te.interline = interline;
        te.interlineUnit = interlineUnit;
        return te;
    }

    /**
     * @return a copy of the environment, but in a cramped style.
     */
    public TeXEnvironment crampStyle() {
        TeXEnvironment s = copy();
        s.style = (style % 2 == 1 ? style : style + 1);
        return s;
    }

    /**
     *
     * @return a copy of the environment, but in denominator style.
     */
    public TeXEnvironment denomStyle() {
        TeXEnvironment s = copy();
        s.style = 2 * (style / 2) + 1 + 2 - 2 * (style / 6);
        return s;
    }

    /**
     *
     * @return the background color setting
     */
    public TeXColor getBackground() {
        return background;
    }

    /**
     *
     * @return the foreground color setting
     */
    public TeXColor getColor() {
        return color;
    }

    /**
     *
     * @return the point size of the TeXFont
     */
    public float getSize() {
        return tf.getSize();
    }

    /**
     *
     * @return the current style
     */
    public int getStyle() {
        return style;
    }

    public void setStyle(int style) {
        this.style = style;
    }

    /**
     * @return the current textStyle
     */
    public String getTextStyle() {
        return textStyle;
    }

    public void setTextStyle(String textStyle) {
        this.textStyle = textStyle;
    }

    /**
     * @return the current textStyle
     */
    public boolean getSmallCap() {
        return smallCap;
    }

    public void setSmallCap(boolean smallCap) {
        this.smallCap = smallCap;
    }

    /**
     *
     * @return the TeXFont to be used
     */
    public TeXFont getTeXFont() {
        return tf;
    }

    /**
     *
     * @return a copy of the environment, but in numerator style.
     */
    public TeXEnvironment numStyle() {
        TeXEnvironment s = copy();
        s.style = style + 2 - 2 * (style / 6);
        return s;
    }

    /**
     * Resets the color settings.
     *
     */
    public void reset() {
        color = null;
        background = null;
    }

    /**
     *
     * @return a copy of the environment, but with the style changed for roots
     */
    public TeXEnvironment rootStyle() {
        TeXEnvironment s = copy();
        s.style = TeXConstants.STYLE_SCRIPT_SCRIPT;
        return s;
    }

    /**
     *
     * @param c the background color to be set
     */
    public void setBackground(TeXColor c) {
        background = c;
    }

    /**
     *
     * @param c the foreground color to be set
     */
    public void setColor(TeXColor c) {
        color = c;
    }

    /**
     *
     * @return a copy of the environment, but in subscript style.
     */
    public TeXEnvironment subStyle() {
        TeXEnvironment s = copy();
        s.style = 2 * (style / 4) + 4 + 1;
        return s;
    }

    /**
     *
     * @return a copy of the environment, but in superscript style.
     */
    public TeXEnvironment supStyle() {
        TeXEnvironment s = copy();
        s.style = 2 * (style / 4) + 4 + (style % 2);
        return s;
    }

    public float getSpace() {
        return tf.getSpace(style) * tf.getScaleFactor();
    }

    public void setLastFontId(int id) {
        lastFontId = id;
    }

    public int getLastFontId() {
        // if there was no last font id (whitespace boxes only), use default "mu font"
        return (lastFontId == TeXFont.NO_FONT ? tf.getMuFontId() : lastFontId);
    }
}
