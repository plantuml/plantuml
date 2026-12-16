/* TeXInsets.java
 * =========================================================================
 * This file is NOT part of upstream JLaTeXMath, it was added for PLAN.md
 * (phase 3: no java.awt). It replaces java.awt.Insets.
 * It is released under the same terms as the library:
 *
 * SPDX-License-Identifier: GPL-2.0-or-later WITH Classpath-exception-2.0 OR MIT
 *
 * that is, at your option, the GNU General Public License version 2 or later
 * with the Classpath exception, or the MIT License (see the LICENSE-MIT file
 * and readme.md in this directory).
 * =========================================================================
 */

package org.scilab.forge.jlatexmath;

/**
 * The space around a {@link TeXIcon}, in pixels (what {@code java.awt.Insets}
 * was).
 */
public class TeXInsets {

    public int top;
    public int left;
    public int bottom;
    public int right;

    public TeXInsets(int top, int left, int bottom, int right) {
        this.top = top;
        this.left = left;
        this.bottom = bottom;
        this.right = right;
    }
}
