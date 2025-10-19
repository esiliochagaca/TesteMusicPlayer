package com.example.esilioleitor.fragment;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.esilioleitor.R;
import com.example.esilioleitor.adapter.PlaylistAdapter;
import com.example.esilioleitor.contract.Contract; // Corrigido
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;
import com.example.esilioleitor.presenter.MusicPlayerPresenter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class PlaylistFragment extends Fragment implements Contract.View {

    private Contract.Presenter presenter;
    private PlaylistAdapter playlistAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_playlist, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewPlaylists);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        playlistAdapter = new PlaylistAdapter();
        recyclerView.setAdapter(playlistAdapter);

        FloatingActionButton fab = view.findViewById(R.id.fab_add_playlist);
        fab.setOnClickListener(v -> showCreatePlaylistDialog());

        presenter = MusicPlayerPresenter.getInstance(getContext());
        presenter.attachView(this);
        presenter.loadPlaylists();

        return view;
    }

    private void showCreatePlaylistDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Nova Playlist");

        final EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        builder.setPositiveButton("Criar", (dialog, which) -> {
            String playlistName = input.getText().toString();
            presenter.createPlaylist(playlistName);
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detachView();
    }

    @Override
    public void displayPlaylists(List<Playlist> playlists) {
        playlistAdapter.setPlaylists(playlists);
    }

    @Override
    public void showErrorMessage(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override public void displaySongList(List<Song> songs) {}
    @Override public void updateSongInfo(String title, String artist, String albumArtPath) {}
    @Override public void updatePlayPauseButton(boolean isPlaying) {}
    @Override public void updateSeekBar(int progress, int max) {}
    @Override public void updateTimers(String currentTime, String totalTime) {}
    @Override public void updateShuffleButton(boolean isActive) {}
    @Override public void updateRepeatButton(boolean isActive) {}

    @Override
    public Context getContext() {
        return getActivity();
    }
}
