package com.example.esilioleitor.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.esilioleitor.model.Song;

import java.util.List;

@Dao
public interface SongDao {

    @Insert
    void insertAllSongs(List<Song> songs);

    @Query("SELECT * FROM songs")
    List<Song> getAllSongs();

    @Insert
    long insertPlaylist(com.example.esilioleitor.model.Playlist playlist);
}
