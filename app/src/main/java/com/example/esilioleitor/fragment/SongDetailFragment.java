package com.example.esilioleitor.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.esilioleitor.R;
import com.example.esilioleitor.contract.Contract; // Corrigido
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;
import com.example.esilioleitor.presenter.MusicPlayerPresenter;

import java.util.List;

public class SongDetailFragment extends Fragment implements Contract.View {

    private Contract.Presenter presenter;

    private ImageView albumArt;
    private TextView songTitle, songArtist, currentTime, totalDuration;
    private SeekBar seekBar;
    private ImageButton playPauseButton, nextButton, prevButton, shuffleButton, repeatButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_song_detail, container, false);

        albumArt = view.findViewById(R.id.album_art);
        songTitle = view.findViewById(R.id.song_title);
        songArtist = view.findViewById(R.id.song_artist);
        currentTime = view.findViewById(R.id.current_time);
        totalDuration = view.findViewById(R.id.total_duration);
        seekBar = view.findViewById(R.id.seek_bar);
        playPauseButton = view.findViewById(R.id.play_pause_button);
        nextButton = view.findViewById(R.id.next_button);
        prevButton = view.findViewById(R.id.prev_button);
        shuffleButton = view.findViewById(R.id.shuffle_button);
        repeatButton = view.findViewById(R.id.repeat_button);

        presenter = MusicPlayerPresenter.getInstance(getContext());
        presenter.attachView(this);

        playPauseButton.setOnClickListener(v -> presenter.onPlayPauseClicked());
        nextButton.setOnClickListener(v -> presenter.onNextClicked());
        prevButton.setOnClickListener(v -> presenter.onPreviousClicked());
        shuffleButton.setOnClickListener(v -> presenter.onShuffleClicked());
        repeatButton.setOnClickListener(v -> presenter.onRepeatClicked());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    presenter.onSeekBarPositionChanged(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detachView();
    }

    @Override
    public void displaySongList(List<Song> songs) {
        // This is handled in LibraryFragment
    }

    @Override
    public void showErrorMessage(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void updateSongInfo(String title, String artist, String albumArtPath) {
        songTitle.setText(title);
        songArtist.setText(artist);
        if (albumArtPath != null) {
            Glide.with(this).load(albumArtPath).into(albumArt);
        } else {
            Glide.with(this).load(R.drawable.icons8_musical_50).into(albumArt);
        }
    }

    @Override
    public void updatePlayPauseButton(boolean isPlaying) {
        playPauseButton.setImageResource(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
    }

    @Override
    public void updateSeekBar(int progress, int max) {
        seekBar.setMax(max);
        seekBar.setProgress(progress);
    }

    @Override
    public void updateTimers(String currentTime, String totalTime) {
        this.currentTime.setText(currentTime);
        this.totalDuration.setText(totalTime);
    }

    @Override
    public void updateShuffleButton(boolean isActive) {
        shuffleButton.setActivated(isActive);
    }

    @Override
    public void updateRepeatButton(boolean isActive) {
        repeatButton.setActivated(isActive);
    }

    @Override
    public Context getContext() {
        return getActivity();
    }

    @Override
    public void displayPlaylists(List<Playlist> playlists) {
        // This is handled in PlaylistFragment
    }
}
