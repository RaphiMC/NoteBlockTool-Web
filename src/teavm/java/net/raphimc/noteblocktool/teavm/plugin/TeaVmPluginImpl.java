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
package net.raphimc.noteblocktool.teavm.plugin;

import net.raphimc.noteblocktool.teavm.plugin.transformer.MethodSubstitutionTransformer;
import org.teavm.backend.javascript.TeaVMJavaScriptHost;
import org.teavm.dependency.DependencyListener;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.vm.spi.TeaVMHost;
import org.teavm.vm.spi.TeaVMPlugin;

public class TeaVmPluginImpl implements TeaVMPlugin {

    @Override
    public void install(final TeaVMHost host) {
        host.getExtension(TeaVMJavaScriptHost.class).add(new RenderListenerImpl());

        final MethodSubstitutionTransformer transformer = new MethodSubstitutionTransformer();
        host.add((DependencyListener) transformer);
        host.add((ClassHolderTransformer) transformer);
    }

}
