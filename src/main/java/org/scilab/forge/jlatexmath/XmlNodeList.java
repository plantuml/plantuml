/* XmlNodeList.java
 * =========================================================================
 * This file is NOT part of upstream JLaTeXMath, it was added for PLAN.md
 * (phase 3, step 3d). The list that XmlElement.getElementsByTagName gives, as org.w3c.dom.NodeList did.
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

import java.util.List;

public final class XmlNodeList {

    private final List<XmlElement> elements;

    XmlNodeList(List<XmlElement> elements) {
        this.elements = elements;
    }

    public int getLength() {
        return elements.size();
    }

    /** The element at this index, or null if there is none. */
    public XmlElement item(int index) {
        if (index < 0 || index >= elements.size()) {
            return null;
        }
        return elements.get(index);
    }
}
