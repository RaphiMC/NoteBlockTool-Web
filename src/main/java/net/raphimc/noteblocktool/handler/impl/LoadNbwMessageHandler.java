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
package net.raphimc.noteblocktool.handler.impl;

import com.google.common.base.Stopwatch;
import net.raphimc.noteblocklib.NoteBlockLib;
import net.raphimc.noteblocklib.format.SongFormat;
import net.raphimc.noteblocklib.format.nbs.model.NbsSong;
import net.raphimc.noteblocklib.model.song.Song;
import net.raphimc.noteblocklib.util.SongUtil;
import net.raphimc.noteblockrenderer.provider.impl.MapSoundProvider;
import net.raphimc.noteblocktool.NoteBlockTool;
import net.raphimc.noteblocktool.handler.MessageHandler;
import net.raphimc.noteblocktool.message.backend.SongLoadedMessage;
import net.raphimc.noteblocktool.message.backend.StatusMessage;
import net.raphimc.noteblocktool.message.frontend.LoadNbwMessage;
import net.raphimc.noteblocktool.util.HttpUtil;
import net.raphimc.noteblocktool.util.StringUtil;
import org.teavm.jso.ajax.XMLHttpRequest;
import org.teavm.jso.core.JSNumber;
import org.teavm.jso.typedarrays.ArrayBuffer;
import org.teavm.jso.typedarrays.Int8Array;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class LoadNbwMessageHandler extends MessageHandler<LoadNbwMessage> {

    public LoadNbwMessageHandler() {
        super(StatusMessage.CONTEXT_MAIN);
    }

    @Override
    public void handleMessage(final LoadNbwMessage message) throws Exception {
        final Stopwatch stopwatch = Stopwatch.createStarted();

        this.postStatusMessage("Fetching download URL");
        final XMLHttpRequest openRequest = new XMLHttpRequest();
        openRequest.open("GET", HttpUtil.withCorsProxy("https://api.noteblock.world/v1/song/" + message.getId() + "/open", Map.entry("src", "downloadButton")), false);
        openRequest.setResponseType("text");
        openRequest.send();
        if (openRequest.getStatus() != HttpURLConnection.HTTP_OK || openRequest.getResponse() == null) {
            throw new IOException("Failed to fetch download URL: " + openRequest.getStatus() + " " + openRequest.getResponseText());
        }
        final String downloadUrl = openRequest.getResponseText();

        this.postStatusMessage("Downloading song archive");
        final XMLHttpRequest downloadRequest = new XMLHttpRequest();
        downloadRequest.open("GET", HttpUtil.withCorsProxy(downloadUrl), false);
        downloadRequest.setResponseType("arraybuffer");
        downloadRequest.send();
        if (downloadRequest.getStatus() != HttpURLConnection.HTTP_OK || downloadRequest.getResponse() == null) {
            throw new IOException("Failed to download song archive: HTTP " + downloadRequest.getStatus());
        }
        final byte[] songArchive = new Int8Array((ArrayBuffer) downloadRequest.getResponse()).copyToJavaArray();

        this.postStatusMessage("Extracting song archive");
        final Map<String, byte[]> files = new HashMap<>();
        final ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(songArchive));
        ZipEntry zipEntry;
        while ((zipEntry = zipInputStream.getNextEntry()) != null) {
            if (!zipEntry.isDirectory()) {
                files.put(zipEntry.getName(), zipInputStream.readAllBytes());
            }
        }
        final byte[] songBytes = files.get("song.nbs");
        if (songBytes == null) {
            throw new IOException("Song archive does not contain song.nbs");
        }

        this.postStatusMessage("Parsing song");
        final Song song = NoteBlockLib.readSong(songBytes, SongFormat.NBS, "NoteBlockWorld Song #" + message.getId());
        song.getNotes().removeSilentNotes();
        NoteBlockTool.instance().setSong(song);

        final Map<String, byte[]> sounds = new HashMap<>();
        for (Map.Entry<String, byte[]> entry : files.entrySet()) {
            if (entry.getKey().startsWith("sounds/")) {
                sounds.put(entry.getKey().substring(7), entry.getValue());
            }
        }
        NoteBlockTool.instance().setBundledSoundProvider(new MapSoundProvider(sounds));

        this.postStatusMessage("Building song metadata");
        final SongLoadedMessage songLoadedMessage = SongLoadedMessage.create();
        songLoadedMessage.setFileName(song.getFileName());
        songLoadedMessage.setFileSize(StringUtil.formatByteCount(songBytes.length));
        songLoadedMessage.setTitle(song.getTitleOrFileName());
        songLoadedMessage.setAuthor(song.getAuthor());
        songLoadedMessage.setOriginalAuthor(song.getOriginalAuthor());
        songLoadedMessage.setDescription(song.getDescription());
        songLoadedMessage.setHumanReadableLength(song.getHumanReadableLength());
        songLoadedMessage.setLengthInSeconds(song.getLengthInSeconds());
        songLoadedMessage.setNoteCount(song.getNotes().getNoteCount());
        songLoadedMessage.setHumanReadableTempoRange(song.getTempoEvents().getHumanReadableTempoRange());
        songLoadedMessage.setInstruments(SongUtil.getUsedInstruments(song).stream().map(StringUtil::getInstrumentDisplayName).toArray(String[]::new));
        if (song instanceof NbsSong nbsSong) {
            songLoadedMessage.setNbsVersion(JSNumber.valueOf(nbsSong.getVersion()));
        }
        this.postMessage(songLoadedMessage);

        this.postStatusMessage("Loaded NoteBlockWorld song " + message.getId() + " in " + stopwatch);
    }

}
