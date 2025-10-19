package com.example.esilioleitor;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.esilioleitor.adapter.SongAdapter;
import com.example.esilioleitor.contract.Contract;
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;
import com.example.esilioleitor.presenter.MusicPlayerPresenter;
import com.example.esilioleitor.recognizer.AcrCloudRecognizer;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements Contract.View, SongAdapter.OnSongClickListener, AcrCloudRecognizer.RecognitionListener {

    private Contract.Presenter presenter;
    private SongAdapter songAdapter;
    private AcrCloudRecognizer acrCloudRecognizer;

    // Views
    private ImageView albumArt;
    private TextView songTitle, songArtist, currentTime, totalDuration;
    private SeekBar seekBar;
    private ImageButton playPauseButton, nextButton, prevButton, shuffleButton, repeatButton;
    private RecyclerView recyclerViewSongs;

    // Launchers de Permissão
    private final ActivityResultLauncher<String> requestReadPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), this::onReadPermissionResult);

    private final ActivityResultLauncher<String> requestRecordPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), this::onRecordPermissionResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupToolbar();
        initViews();
        setupRecyclerView();
        setupPresenter();
        setupClickListeners();
        setupAcrCloud();

        checkAndRequestReadPermission();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void initViews() {
        albumArt = findViewById(R.id.album_art);
        songTitle = findViewById(R.id.song_title);
        songArtist = findViewById(R.id.song_artist);
        currentTime = findViewById(R.id.current_time);
        totalDuration = findViewById(R.id.total_duration);
        seekBar = findViewById(R.id.seek_bar);
        playPauseButton = findViewById(R.id.play_pause_button);
        nextButton = findViewById(R.id.next_button);
        prevButton = findViewById(R.id.prev_button);
        shuffleButton = findViewById(R.id.shuffle_button);
        repeatButton = findViewById(R.id.repeat_button);
        recyclerViewSongs = findViewById(R.id.recyclerViewSongs);
    }

    private void setupRecyclerView() {
        recyclerViewSongs.setLayoutManager(new LinearLayoutManager(this));
        songAdapter = new SongAdapter(this);
        recyclerViewSongs.setAdapter(songAdapter);
    }

    private void setupPresenter() {
        presenter = MusicPlayerPresenter.getInstance(this);
        presenter.attachView(this);
    }

    private void setupAcrCloud() {
        acrCloudRecognizer = new AcrCloudRecognizer(
                this,
                "identify-eu-west-1.acrcloud.com",
                "470c3f5144037d31aac28fb7bc830d43",
                "3W1AGm7QbTsjQM92zHUxsGemUtYaAZbUuCZ9CPkd",
                this
        );
    }

    private void setupClickListeners() {
        playPauseButton.setOnClickListener(v -> presenter.onPlayPauseClicked());
        nextButton.setOnClickListener(v -> presenter.onNextClicked());
        prevButton.setOnClickListener(v -> presenter.onPreviousClicked());
        shuffleButton.setOnClickListener(v -> presenter.onShuffleClicked());
        repeatButton.setOnClickListener(v -> presenter.onRepeatClicked());

        FloatingActionButton fabRecognize = findViewById(R.id.fab_recognize);
        fabRecognize.setOnClickListener(v -> checkAndRequestRecordPermission());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    presenter.onSeekBarPositionChanged(progress);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // --- Lógica de Permissões ---

    private void checkAndRequestReadPermission() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ?
                Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            presenter.loadSongs();
        } else {
            requestReadPermissionLauncher.launch(permission);
        }
    }

    private void checkAndRequestRecordPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRecognition();
        } else {
            requestRecordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void onReadPermissionResult(boolean isGranted) {
        if (isGranted) {
            presenter.loadSongs();
        } else {
            showErrorMessage("Permissão de leitura negada. Não é possível carregar as músicas.");
        }
    }

    private void onRecordPermissionResult(boolean isGranted) {
        if (isGranted) {
            startRecognition();
        } else {
            showErrorMessage("Permissão de gravação negada. Não é possível reconhecer a música.");
        }
    }

    private void startRecognition() {
        acrCloudRecognizer.start();
        Toast.makeText(this, "A ouvir...", Toast.LENGTH_SHORT).show();
    }

    // --- Ciclo de Vida e Menus ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_playlists) {
            showErrorMessage("Ecrã de Playlists (a implementar)");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
        acrCloudRecognizer.release();
    }

    // --- Callbacks do Contrato e Adapters ---

    @Override
    public void displaySongList(List<Song> songs) {
        songAdapter.setSongs(songs);
    }

    @Override
    public void showErrorMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void updateSongInfo(String title, String artist, String albumArtPath) {
        songTitle.setText(title);
        songArtist.setText(artist);
        Glide.with(this).load(albumArtPath != null ? albumArtPath : R.drawable.icons8_musical_50).into(albumArt);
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
    public void onSongClick(Song song) {
        presenter.onSongSelected(song);
    }

    @Override
    public Context getContext() {
        return this;
    }

    // --- Callbacks do ACRCloud ---

    @Override
    public void onResult(String title, String artist) {
        runOnUiThread(() -> {
            String resultText = "Música Encontrada: " + title + " - " + artist;
            Toast.makeText(getApplicationContext(), resultText, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onError(String message) {
        runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Erro: " + message, Toast.LENGTH_LONG).show());
    }
    
    // --- Não utilizado ---
    @Override public void displayPlaylists(List<Playlist> playlists) {}
}
