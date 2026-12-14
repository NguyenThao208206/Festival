import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group3.fesnews.R;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.Location;
import com.group3.fesnews.model.Address;

import java.util.ArrayList;
import java.util.List;

public class FestivalSearchAdapter extends RecyclerView.Adapter<FestivalSearchAdapter.FestivalViewHolder> {

    private final List<Festival> festivals = new ArrayList<>();

    public void setData(List<Festival> data) {
        festivals.clear();

        if (data != null) {
            festivals.addAll(data);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FestivalViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_festival, parent, false);

        return new FestivalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull FestivalViewHolder holder, int position) {

        Festival festival = festivals.get(position);

        holder.tvName.setText(festival.getName());

        if (festival.getCat() != null) {
            holder.tvCategory.setText(
                    festival.getCat().getDisplayName()
            );
        } else {
            holder.tvCategory.setText("Chưa phân loại");
        }

        holder.tvLocation.setText(getProvince(festival));

        holder.tvDescription.setText(
                festival.getDescription() == null
                        ? ""
                        : festival.getDescription()
        );
    }

    private String getProvince(Festival festival) {
        Location location = festival.getLocation();

        if (location == null || location.getAddress() == null) {
            return "Chưa cập nhật địa điểm";
        }

        Address address = location.getAddress();

        String province = address.getProvince();

        return province == null || province.trim().isEmpty()
                ? "Chưa cập nhật địa điểm"
                : province;
    }

    @Override
    public int getItemCount() {
        return festivals.size();
    }

    static class FestivalViewHolder extends RecyclerView.ViewHolder {

        TextView tvName;
        TextView tvCategory;
        TextView tvLocation;
        TextView tvDescription;

        public FestivalViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tv_festival_name);
            tvCategory = itemView.findViewById(R.id.tv_festival_category);
            tvLocation = itemView.findViewById(R.id.tv_festival_location);
            tvDescription = itemView.findViewById(R.id.tv_festival_description);
        }
    }

}
