package com.example.smartlearnfinal.Utils;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartlearnfinal.Model.Quiz;
import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.View.QuizLandingActivity;
import com.example.smartlearnfinal.View.QuizSummaryActivity;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.ViewHolder> {

    private List<Quiz> quizList;
    private Context context;

    public QuizAdapter(List<Quiz> quizList, Context context) {
        this.quizList = quizList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.quiz_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);

        holder.quizTitleText.setText(quiz.getQuizTitle());
        holder.quizDescriptionText.setText(quiz.getQuizInfo());

        Glide.with(holder.itemView.getContext())
                .load(quiz.getQuizImageUrl())
                .into(holder.quizImageView);

        // Debugging: Log the correct quizId before passing it
        Log.d("QuizAdapter", "Passing Correct Quiz ID: " + quiz.getQuizId());

        // Handle quiz click to open QuizSummaryActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), QuizSummaryActivity.class);
            intent.putExtra("quizId", quiz.getQuizId()); // ✅ Pass the correct `quizId`
            holder.itemView.getContext().startActivity(intent);
        });
    }




    @Override
    public int getItemCount() {
        return quizList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView quizTitleText, quizDescriptionText;
        ImageView quizImageView;

        public ViewHolder(View itemView) {
            super(itemView);
            quizTitleText = itemView.findViewById(R.id.quizTitleText);
            quizDescriptionText = itemView.findViewById(R.id.quizDescriptionText);
            quizImageView = itemView.findViewById(R.id.quizImageView);
        }
    }
}
