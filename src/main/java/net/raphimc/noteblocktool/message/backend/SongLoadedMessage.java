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
import org.teavm.jso.core.JSNumber;
import org.teavm.jso.core.JSObjects;

public interface SongLoadedMessage extends Message {

    String TYPE = "song-loaded";

    static SongLoadedMessage create() {
        final SongLoadedMessage songLoadedMessage = JSObjects.create();
        songLoadedMessage.setType(TYPE);
        return songLoadedMessage;
    }

    @JSProperty
    void setFileName(final String fileName);

    @JSProperty
    void setFileSize(final String fileSize);

    @JSProperty
    void setTitle(final String title);

    @JSProperty
    void setAuthor(final String author);

    @JSProperty
    void setOriginalAuthor(final String originalAuthor);

    @JSProperty
    void setDescription(final String description);

    @JSProperty
    void setHumanReadableLength(final String length);

    @JSProperty
    void setLengthInSeconds(final int seconds);

    @JSProperty
    void setNoteCount(final int noteCount);

    @JSProperty
    void setHumanReadableTempoRange(final String tempo);

    @JSProperty
    void setInstruments(final String[] instruments);

    @JSProperty
    void setNbsVersion(final JSNumber nbsVersion);

}
