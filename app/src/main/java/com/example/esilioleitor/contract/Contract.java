package com.example.esilioleitor.contract;

import android.content.Context;
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;
import java.util.List;

public interface Contract {
    interface View {
        void updateSongInfo(String title, String artist, String albumArtPath);
        void updatePlayPauseButton(boolean isPlaying);
        void updateSeekBar(int progress, int max);
        void updateTimers(String currentTime, String totalTime);
        void updateShuffleButton(boolean isActive);
        void updateRepeatButton(boolean isActive);

        // Métodos para carregar listas
        void displaySongList(List<Song> songs);
        void displayPlaylists(List<Playlist> playlists);

        void showErrorMessage(String message);
        Context getContext();
    }

    interface Presenter {
        void attachView(View view);
        void detachView();

        // Carregamento de dados
        void loadSongs();
        void loadPlaylists();

        // Ações do usuário
        void onSongSelected(Song song);
        void onPlayPauseClicked();
        void onNextClicked();
        void onPreviousClicked();
        void onSeekBarPositionChanged(int progress);
        void onShuffleClicked();
        void onRepeatClicked();
        void onSearchQuery(String query);

        // Ações de Playlist
        void createPlaylist(String name);
        void addSongToPlaylist(Song song, long playlistId);
    }
}
