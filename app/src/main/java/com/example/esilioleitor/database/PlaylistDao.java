package com.example.esilioleitor.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.esilioleitor.model.Playlist;

import java.util.List;

@Dao
public interface PlaylistDao {

    @Insert
    long insert(Playlist playlist);

    @Query("SELECT * FROM playlists")
    List<Playlist> getAllPlaylists();

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    void deletePlaylist(long playlistId);
}
