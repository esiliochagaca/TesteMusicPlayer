package com.example.esilioleitor.model;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por carregar metadados de músicas do MediaStore do dispositivo.
 */
public class MediaLoader {

    private static final String TAG = "MediaLoader";

    public List<Song> loadSongsFromDevice(Context context) {
        List<Song> songs = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();

        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DATA, // path
                MediaStore.Audio.Media.DURATION
        };

        // Filtra para pegar apenas músicas (não toques ou notificações) com mais de 30 segundos
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0 AND "
                + MediaStore.Audio.Media.DURATION + " >= 30000";

        try (Cursor cursor = contentResolver.query(uri, projection, selection, null, MediaStore.Audio.Media.TITLE + " ASC")) {

            if (cursor == null) {
                Log.e(TAG, "Cursor de músicas nulo.");
                return songs;
            }

            int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
            int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
            int pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
            int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idColumn);
                String title = cursor.getString(titleColumn);
                String artist = cursor.getString(artistColumn);
                String path = cursor.getString(pathColumn);
                int duration = cursor.getInt(durationColumn);

                // Cria o URI de conteúdo para a música, que é a forma robusta de acessá-la
                Uri contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);

                Song song = new Song(id, title, artist, path, duration, contentUri.toString());
                songs.add(song);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar músicas do dispositivo: " + e.getMessage());
        }

        Log.d(TAG, songs.size() + " músicas encontradas.");
        return songs;
    }
}
