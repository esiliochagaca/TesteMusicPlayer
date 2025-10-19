package com.example.esilioleitor.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.esilioleitor.R;
import com.example.esilioleitor.adapter.SongAdapter;
import com.example.esilioleitor.contract.Contract;
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;

import java.util.List;

// ESTE FICHEIRO FOI ESVAZIADO PARA EVITAR ERROS DE COMPILAÇÃO.
// A LÓGICA FOI MOVIDA PARA A MAINACTIVITY.
public class LibraryFragment extends Fragment implements Contract.View, SongAdapter.OnSongClickListener, SongAdapter.OnSongLongClickListener {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Retorna uma view vazia para não causar erros.
        return new View(getContext());
    }

    // Métodos da interface esvaziados para não fazerem nada.
    @Override public void displaySongList(List<Song> songs) {}
    @Override public void displayPlaylists(List<Playlist> playlists) {}
    @Override public void showErrorMessage(String message) {}
    @Override public void onSongClick(Song song) { 
        // O código que causava o erro foi removido.
    }
    @Override public void onSongLongClick(Song song) {}
    @Override public void updateSongInfo(String title, String artist, String albumArtPath) {}
    @Override public void updatePlayPauseButton(boolean isPlaying) {}
    @Override public void updateSeekBar(int progress, int max) {}
    @Override public void updateTimers(String currentTime, String totalTime) {}
    @Override public void updateShuffleButton(boolean isActive) {}
    @Override public void updateRepeatButton(boolean isActive) {}
    @Override public Context getContext() { return getActivity(); }
}
