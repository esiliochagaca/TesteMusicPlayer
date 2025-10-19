package com.example.esilioleitor.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.PlaylistSongCrossRef;
import com.example.esilioleitor.model.Song;

@Database(entities = {Song.class, Playlist.class, PlaylistSongCrossRef.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {

    public abstract SongDao songDao();
    public abstract PlaylistDao playlistDao();
    public abstract PlaylistSongDao playlistSongDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "music_database")
                            .fallbackToDestructiveMigration() // Adicionado para lidar com a atualização do esquema
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
