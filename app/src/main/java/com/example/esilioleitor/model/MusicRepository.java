package com.example.esilioleitor.model;

import android.content.Context;

import com.example.esilioleitor.database.AppDatabase;
import com.example.esilioleitor.database.PlaylistDao;
import com.example.esilioleitor.database.PlaylistSongDao;
import com.example.esilioleitor.database.SongDao;

import java.util.List;

public class MusicRepository {

    private final SongDao songDao;
    private final PlaylistDao playlistDao;
    private final PlaylistSongDao playlistSongDao;
    private final MediaLoader mediaLoader;

    public MusicRepository(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        songDao = database.songDao();
        playlistDao = database.playlistDao();
        playlistSongDao = database.playlistSongDao();
        mediaLoader = new MediaLoader();
    }

    public List<Song> getSongs(Context context) {
        List<Song> songs = songDao.getAllSongs();
        if (songs == null || songs.isEmpty()) {
            songs = mediaLoader.loadSongsFromDevice(context);
            songDao.insertAllSongs(songs);
        }
        return songs;
    }

    public long createPlaylist(Playlist playlist) {
        return playlistDao.insert(playlist);
    }

    public List<Playlist> getAllPlaylists() {
        return playlistDao.getAllPlaylists();
    }

    public void addSongToPlaylist(long songId, long playlistId) {
        PlaylistSongCrossRef crossRef = new PlaylistSongCrossRef(playlistId, songId);
        playlistSongDao.insert(crossRef);
    }
}
