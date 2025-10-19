package com.example.esilioleitor.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import com.example.esilioleitor.model.PlaylistSongCrossRef;

@Dao
public interface PlaylistSongDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(PlaylistSongCrossRef playlistSong);
}
