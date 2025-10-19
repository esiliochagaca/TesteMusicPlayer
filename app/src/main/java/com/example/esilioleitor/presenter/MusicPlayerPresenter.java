package com.example.esilioleitor.presenter;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import com.example.esilioleitor.contract.Contract;
import com.example.esilioleitor.model.MusicRepository;
import com.example.esilioleitor.model.Playlist;
import com.example.esilioleitor.model.Song;
import com.example.esilioleitor.service.MusicService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicPlayerPresenter implements Contract.Presenter {

    private static final String TAG = "MusicPlayerPresenter";
    private static volatile MusicPlayerPresenter instance;

    private Contract.View view;
    private MusicService musicService;
    private boolean isServiceBound = false;
    private MusicRepository musicRepository;

    private List<Song> originalSongList = new ArrayList<>();
    private List<Song> shuffledSongList = new ArrayList<>();
    private int currentSongIndex = -1;

    private boolean isShuffleOn = false;
    private boolean isRepeatOn = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private MusicPlayerPresenter(Context context) {
        musicRepository = new MusicRepository(context.getApplicationContext());
    }

    public static MusicPlayerPresenter getInstance(Context context) {
        if (instance == null) {
            synchronized (MusicPlayerPresenter.class) {
                if (instance == null) {
                    instance = new MusicPlayerPresenter(context);
                }
            }
        }
        return instance;
    }

    @Override
    public void attachView(Contract.View view) {
        this.view = view;
        bindToService();
    }

    @Override
    public void detachView() {
        handler.removeCallbacks(seekBarUpdateRunnable);
        if (isServiceBound && view != null) {
            view.getContext().unbindService(serviceConnection);
            isServiceBound = false;
        }
        this.view = null;
    }

    private void bindToService() {
        if (view != null) {
            Intent intent = new Intent(view.getContext(), MusicService.class);
            view.getContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            isServiceBound = true;
            musicService.setOnCompletionCallback(() -> onSongCompletion());
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
        }
    };

    @Override
    public void loadSongs() {
        executor.execute(() -> {
            originalSongList = musicRepository.getSongs(view.getContext());
            handler.post(() -> {
                if (view != null) {
                    view.displaySongList(originalSongList);
                }
            });
        });
    }

    @Override
    public void loadPlaylists() {
        executor.execute(() -> {
            List<Playlist> playlists = musicRepository.getAllPlaylists();
            handler.post(() -> {
                if (view != null) {
                    view.displayPlaylists(playlists);
                }
            });
        });
    }

    @Override
    public void onSongSelected(Song song) {
        List<Song> currentList = isShuffleOn ? shuffledSongList : originalSongList;
        currentSongIndex = currentList.indexOf(song);

        if (currentSongIndex != -1 && isServiceBound) {
            musicService.setSong(song);
            musicService.play();
            updateUiForNewSong(song);
        }
    }

    @Override
    public void onPlayPauseClicked() {
        if (!isServiceBound) return;

        if (musicService.isPlaying()) {
            musicService.pause();
            if (view != null) view.updatePlayPauseButton(false);
            handler.removeCallbacks(seekBarUpdateRunnable);
        } else {
            if (currentSongIndex == -1 && !originalSongList.isEmpty()) {
                onSongSelected(originalSongList.get(0));
            } else {
                musicService.play();
                if (view != null) view.updatePlayPauseButton(true);
                handler.post(seekBarUpdateRunnable);
            }
        }
    }

    private void updateUiForNewSong(Song song) {
        if (view != null) {
            view.updateSongInfo(song.getTitle(), song.getArtist(), song.getPath());
            view.updatePlayPauseButton(true);
        }
        handler.post(seekBarUpdateRunnable);
    }

    private final Runnable seekBarUpdateRunnable = new Runnable() {
        @Override
        public void run() {
            if (isServiceBound && musicService.isPlaying() && view != null) {
                int currentPosition = musicService.getCurrentPosition();
                int totalDuration = musicService.getDuration();
                view.updateSeekBar(currentPosition, totalDuration);

                String currentTimeStr = String.format("%02d:%02d", (currentPosition / 1000) / 60, (currentPosition / 1000) % 60);
                String totalTimeStr = String.format("%02d:%02d", (totalDuration / 1000) / 60, (totalDuration / 1000) % 60);
                view.updateTimers(currentTimeStr, totalTimeStr);

                handler.postDelayed(this, 1000);
            }
        }
    };

    private void onSongCompletion() {
        if (isRepeatOn) {
            musicService.seekTo(0);
            musicService.play();
        } else {
            onNextClicked();
        }
    }

    @Override
    public void onNextClicked() {
        if (originalSongList.isEmpty() || !isServiceBound) return;

        List<Song> currentList = isShuffleOn ? shuffledSongList : originalSongList;

        if (isShuffleOn) {
            currentSongIndex = random.nextInt(currentList.size());
        } else {
            currentSongIndex = (currentSongIndex + 1) % currentList.size();
        }

        if (currentSongIndex != -1) {
            onSongSelected(currentList.get(currentSongIndex));
        }
    }

    @Override
    public void onPreviousClicked() {
        if (originalSongList.isEmpty() || !isServiceBound) return;

        if (musicService.getCurrentPosition() > 3000) {
            musicService.seekTo(0);
        } else {
            List<Song> currentList = isShuffleOn ? shuffledSongList : originalSongList;
            currentSongIndex = (currentSongIndex - 1 + currentList.size()) % currentList.size();
            if (currentSongIndex != -1) {
                onSongSelected(currentList.get(currentSongIndex));
            }
        }
    }

    @Override
    public void onSeekBarPositionChanged(int progress) {
        if (isServiceBound) {
            musicService.seekTo(progress);
        }
    }

    @Override
    public void onShuffleClicked() {
        isShuffleOn = !isShuffleOn;
        if (view != null) {
            view.updateShuffleButton(isShuffleOn);
        }

        if (isShuffleOn) {
            shuffledSongList = new ArrayList<>(originalSongList);
            Collections.shuffle(shuffledSongList);
            if (currentSongIndex != -1) {
                Song currentSong = originalSongList.get(currentSongIndex);
                currentSongIndex = shuffledSongList.indexOf(currentSong);
            }
        } else {
            if (currentSongIndex != -1 && !shuffledSongList.isEmpty()) {
                Song currentSong = shuffledSongList.get(currentSongIndex);
                currentSongIndex = originalSongList.indexOf(currentSong);
            }
        }
    }

    @Override
    public void onRepeatClicked() {
        isRepeatOn = !isRepeatOn;
        if (view != null) {
            view.updateRepeatButton(isRepeatOn);
        }
    }

    @Override
    public void createPlaylist(String name) {
        if (name == null || name.trim().isEmpty()) {
            if (view != null) {
                view.showErrorMessage("O nome da playlist não pode ser vazio.");
            }
            return;
        }
        executor.execute(() -> {
            long playlistId = musicRepository.createPlaylist(new Playlist(name.trim()));
            Log.d(TAG, "Playlist '" + name + "' criada com o ID: " + playlistId);
            loadPlaylists();
        });
    }

    @Override
    public void addSongToPlaylist(Song song, long playlistId) {
        executor.execute(() -> {
            musicRepository.addSongToPlaylist(song.getId(), playlistId);
            handler.post(() -> {
                if (view != null) {
                    // Opcional: mostrar uma mensagem de sucesso
                    view.showErrorMessage(song.getTitle() + " adicionada à playlist.");
                }
            });
        });
    }

    @Override
    public void onSearchQuery(String query) {
        // A implementar
    }
}
