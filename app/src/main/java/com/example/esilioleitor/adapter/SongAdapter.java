package com.example.esilioleitor.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.esilioleitor.R;
import com.example.esilioleitor.model.Song;
import java.util.ArrayList;
import java.util.List;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private List<Song> songs = new ArrayList<>();
    private final OnSongClickListener clickListener;
    private OnSongLongClickListener longClickListener; // Opcional

    // Interface para clique normal
    public interface OnSongClickListener {
        void onSongClick(Song song);
    }

    // Interface para clique longo
    public interface OnSongLongClickListener {
        void onSongLongClick(Song song);
    }

    public SongAdapter(OnSongClickListener clickListener) {
        this.clickListener = clickListener;
    }

    // Método para definir o listener de clique longo a partir do Fragment
    public void setOnSongLongClickListener(OnSongLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_songlist, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song currentSong = songs.get(position);
        holder.bind(currentSong, clickListener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    public void setSongs(List<Song> songs) {
        this.songs = songs;
        notifyDataSetChanged();
    }

    static class SongViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView artist;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.text_title);
            artist = itemView.findViewById(R.id.text_artist);
        }

        public void bind(final Song song, final OnSongClickListener clickListener, final OnSongLongClickListener longClickListener) {
            title.setText(song.getTitle());
            artist.setText(song.getArtist());
            
            // Listener de clique normal
            itemView.setOnClickListener(v -> clickListener.onSongClick(song));
            
            // Listener de clique longo
            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onSongLongClick(song);
                    return true; // Indica que o evento foi consumido
                }
                return false;
            });
        }
    }
}
