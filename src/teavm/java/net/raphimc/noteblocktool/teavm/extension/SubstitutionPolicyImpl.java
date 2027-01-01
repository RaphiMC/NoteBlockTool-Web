/*
 * This file is part of NoteBlockTool-Web - https://github.com/RaphiMC/NoteBlockTool-Web
 * Copyright (C) 2026-2027 RK_01/RaphiMC and contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.raphimc.noteblocktool.teavm.extension;

import org.teavm.extension.Autoregistered;
import org.teavm.extension.spi.substitution.SimpleSubstitutionPolicy;
import org.teavm.extension.spi.substitution.SubstitutionSink;

@Autoregistered
public class SubstitutionPolicyImpl extends SimpleSubstitutionPolicy {

    public static final String CLASSLIB_PACKAGE = "net.raphimc.noteblocktool.teavm.classlib";

    @Override
    public void contribute(final SubstitutionSink sink) {
        sink.selectClasses(inPackage("java", true)).packagePrefix(CLASSLIB_PACKAGE);
        sink.selectClasses(inPackage("javax", true)).packagePrefix(CLASSLIB_PACKAGE);
        sink.selectClasses(inPackage("com.sun", true)).packagePrefix(CLASSLIB_PACKAGE);
        sink.selectClasses(named("net.raphimc.audiomixer.io.special.JavaSoundAudioInputStream")).packagePrefix(CLASSLIB_PACKAGE);
    }

}
