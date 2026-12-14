import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group3.fesnews.R;
import com.group3.fesnews.model.FesActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FesActivityAdapte extends RecyclerView.Adapter<FesActivityAdapter.ActivityViewHolder> {

    public static class ActivityItem {
        private final FesActivity activity;
        private final String festivalName;

        public ActivityItem(FesActivity activity, String festivalName) {
            this.activity = activity;
            this.festivalName = festivalName;
        }

        public FesActivity getActivity() {
            return activity;
        }

        public String getFestivalName() {
            return festivalName;
        }
    }

    private final List<ActivityItem> items = new ArrayList<>();

    public void setData(List<ActivityItem> data) {
        items.clear();

        if (data != null) {
            items.addAll(data);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_activity, parent, false);

        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ActivityViewHolder holder, int position) {

        ActivityItem item = items.get(position);
        FesActivity activity = item.getActivity();

        holder.tvName.setText(activity.getName());
        holder.tvFestival.setText(item.getFestivalName());

        String time = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date(activity.getStartTime()));

        holder.tvTime.setText("Thời gian: " + time);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ActivityViewHolder extends RecyclerView.ViewHolder {

        TextView tvName;
        TextView tvFestival;
        TextView tvTime;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tv_activity_name);
            tvFestival = itemView.findViewById(R.id.tv_activity_festival);
            tvTime = itemView.findViewById(R.id.tv_activity_time);
        }
    }
}
