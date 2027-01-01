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
package net.raphimc.noteblocktool.message.backend;

import net.raphimc.noteblocktool.message.Message;
import org.teavm.jso.JSProperty;
import org.teavm.jso.core.JSObjects;
import org.teavm.jso.workers.MessagePort;

public interface CreateSourceDataLineMessage extends Message {

    String TYPE = "create-source-data-line";

    static CreateSourceDataLineMessage create() {
        final CreateSourceDataLineMessage createSourceDataLineMessage = JSObjects.create();
        createSourceDataLineMessage.setType(TYPE);
        return createSourceDataLineMessage;
    }

    static CreateSourceDataLineMessage create(final MessagePort port) {
        final CreateSourceDataLineMessage createSourceDataLineMessage = create();
        createSourceDataLineMessage.setPort(port);
        return createSourceDataLineMessage;
    }

    @JSProperty
    void setPort(final MessagePort port);

}
