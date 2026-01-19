package com.example.essayassistant.ui;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.essayassistant.R;
import com.example.essayassistant.model.EssayRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EssayHistoryAdapter
        extends RecyclerView.Adapter<EssayHistoryAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(EssayRecord record);
    }

    private final Context context;
    private final List<EssayRecord> data;
    private final OnItemClickListener listener;

    // ✅ 正确的构造函数（解决你当前的编译错误）
    public EssayHistoryAdapter(Context context,
                               List<EssayRecord> data,
                               OnItemClickListener listener) {
        this.context = context;
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_essay_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EssayRecord record = data.get(position);

        String title = TextUtils.isEmpty(record.title) ? "无标题" : record.title;
        holder.tvTitle.setText(title);

        holder.tvEssayPreview.setText(
                record.essayText.length() > 50
                        ? record.essayText.substring(0, 50) + "..."
                        : record.essayText
        );

        String time = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.getDefault()
        ).format(new Date(record.createdAt));

        holder.tvTime.setText(time);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvEssayPreview;
        TextView tvTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvEssayPreview = itemView.findViewById(R.id.tvEssayPreview);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
