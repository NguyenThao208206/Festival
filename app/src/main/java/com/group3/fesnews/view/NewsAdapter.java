import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group3.fesnews.R;
import com.group3.fesnews.model.News;

import java.util.ArrayList;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {
    private final List<News> newsList = new ArrayList<>();

    public void setData(List<News> data) {
        newsList.clear();

        if (data != null) {
            newsList.addAll(data);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_news, parent, false);

        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull NewsViewHolder holder, int position) {

        News news = newsList.get(position);

        holder.tvTitle.setText(news.getTitle());

        holder.tvSummary.setText(
                news.getSummary() == null ? "" : news.getSummary()
        );

        holder.tvSource.setText(
                news.getSourceName() == null
                        ? "Nguồn tin"
                        : news.getSourceName()
        );
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvSummary;
        TextView tvSource;

        NewsViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tv_news_title);
            tvSummary = itemView.findViewById(R.id.tv_news_summary);
            tvSource = itemView.findViewById(R.id.tv_news_source);
        }
    }
}


