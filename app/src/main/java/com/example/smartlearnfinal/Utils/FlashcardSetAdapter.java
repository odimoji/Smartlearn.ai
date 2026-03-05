package com.example.smartlearnfinal.Utils;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartlearnfinal.Model.FlashcardSetData;
import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.View.PresentFlashcardsActivity;

import java.util.List;
import java.util.Map;

public class FlashcardSetAdapter extends RecyclerView.Adapter<FlashcardSetAdapter.ViewHolder> {

    private List<FlashcardSetData> flashcardSets;
    private Context context;

    public FlashcardSetAdapter(List<FlashcardSetData> flashcardSets, Context context) {
        this.flashcardSets = flashcardSets;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.flashcard_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FlashcardSetData flashcardSet = flashcardSets.get(position);

        holder.titleTextView.setText(flashcardSet.getTitle());
        holder.descriptionTextView.setText(flashcardSet.getDescription());

        // Navigate to PresentFlashcardsActivity when clicked
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PresentFlashcardsActivity.class);
            intent.putExtra("flashcardSetId", flashcardSet.getFlashcardSetId());
            intent.putExtra("flashcardSetTitle", flashcardSet.getTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return flashcardSets.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, descriptionTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.flashcardSetTitle);
            descriptionTextView = itemView.findViewById(R.id.flashcardSetDescription);
        }
    }
}
