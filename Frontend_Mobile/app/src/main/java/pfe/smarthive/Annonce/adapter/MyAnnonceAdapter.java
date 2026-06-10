package pfe.smarthive.Annonce.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.DescActivity2;
import pfe.smarthive.GestAnnActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.Annonce;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyAnnonceAdapter extends RecyclerView.Adapter<MyAnnonceAdapter.MyAnnonceViewHolder> {
    private List<Annonce> list;
    private Context context;
    private GestAnnActivity mActivity;
    public MyAnnonceAdapter(List<Annonce> list, Context context, GestAnnActivity activity) {
        this.list = list;
        this.context = context;
        this.mActivity = activity;
    }

    public void setGestAnnActivity(GestAnnActivity activity) {
        this.mActivity = activity;
    }

    @NonNull
    @Override
    public MyAnnonceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_annonces2, parent, false);
        return new MyAnnonceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyAnnonceViewHolder holder, int position) {
        Annonce ann = list.get(position);
        holder.bind(ann);
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public class MyAnnonceViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        ImageView imageView;
        TextView t2, t3, tm;
        private int position;

        public MyAnnonceViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.annimage);
            t2 = itemView.findViewById(R.id.anntitle);
            t3 = itemView.findViewById(R.id.anndesc);
            tm = itemView.findViewById(R.id.anndt);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                Annonce clickedItem = list.get(position);
                Intent intent = new Intent(context, DescActivity2.class);
                intent.putExtra("annImg", clickedItem.getImage());
                intent.putExtra("annname", clickedItem.getTitle());
                intent.putExtra("annDes", clickedItem.getDescription());
                intent.putExtra("annid", clickedItem.getAnnonceId());
                Agriculteur agriculteur = clickedItem.getAgriculteur();
                if (agriculteur != null) {
                    intent.putExtra("annagr", agriculteur.getNom());
                }
                context.startActivity(intent);
            }
        }

        @Override
        public boolean onLongClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                showContext(list.get(position).getAnnonceId());
                return true;
            }
            return false;
        }

        private void showContext(final long AnnonceId) {
            View contextMenuView = LayoutInflater.from(context).inflate(R.layout.custom_menu_item2, null);
            final PopupWindow popupWindow = new PopupWindow(
                    contextMenuView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );

            TextView deleteTextView = contextMenuView.findViewById(R.id.deleteTitle);
            ImageView deleteIcon = contextMenuView.findViewById(R.id.deleteIcon);

            View.OnClickListener deleteClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDeleteConfirmationDialog(AnnonceId);
                    popupWindow.dismiss();
                }
            };

            deleteTextView.setOnClickListener(deleteClickListener);
            deleteIcon.setOnClickListener(deleteClickListener);

            TextView updateTextView = contextMenuView.findViewById(R.id.updateTitle);
            ImageView updateIcon = contextMenuView.findViewById(R.id.updateIcon);

            View.OnClickListener updateClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mActivity != null) {
                        mActivity.showupdateAnnonceDialog(AnnonceId, getAdapterPosition());
                    }
                }
            };

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    popupWindow.dismiss();
                }
            }, 5000);
            updateTextView.setOnClickListener(updateClickListener);
            updateIcon.setOnClickListener(updateClickListener);

            popupWindow.showAsDropDown(itemView, 0, -127);
        }

        private void showDeleteConfirmationDialog(final long AnnonceId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_confirmation, null);
            builder.setView(dialogView);

            TextView titleTextView = dialogView.findViewById(R.id.dialogTitle);
            TextView messageTextView = dialogView.findViewById(R.id.dialogMessage);
            Button btnYes = dialogView.findViewById(R.id.btnYes);
            Button btnNo = dialogView.findViewById(R.id.btnNo);

            titleTextView.setText("Confirm Deletion");
            messageTextView.setText("Are you sure you want to delete this announcement?");

            final AlertDialog alertDialog = builder.create();

            btnYes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteAnnonce(AnnonceId);
                    alertDialog.dismiss();
                }
            });

            btnNo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertDialog.dismiss();
                }
            });

            alertDialog.show();
        }

        private void deleteAnnonce(final long AnnonceId) {
            Service service = new Apis().getService();
            Call<Void> call = service.deleteAnnonce(AnnonceId);
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(context, "Annonce deleted successfully", Toast.LENGTH_SHORT).show();
                        removeItem(AnnonceId);
                    } else {
                        Toast.makeText(context, "Failed to delete Annonce", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void removeItem(long AnnonceId) {
            int pos = -1;

            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getAnnonceId() == AnnonceId) {
                    pos = i;
                    break;
                }
            }
            if (pos != -1) {
                list.remove(pos);
                notifyItemRemoved(pos);
            }
        }

        public void bind(Annonce ann) {
            String imagePath = "/data/user/0/pfe.smarthive/cache/" + ann.getImage();

            Glide.with(context)
                    .load(imagePath)
                    .into(imageView);
            t2.setText(String.valueOf(ann.getTitle()));
            t3.setText(String.valueOf(ann.getDescription()));
            tm.setText(String.valueOf(getTimeAgo(ann.getDate())));
        }

        private String getTimeAgo(String inputDate) {
            if (inputDate == null) {
                return "";
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            try {
                Date date = sdf.parse(inputDate);
                long timeInMillis = date.getTime();
                long now = System.currentTimeMillis();
                long differenceMillis = now - timeInMillis;

                if (differenceMillis < DateUtils.MINUTE_IN_MILLIS) {
                    return "now";
                } else if (differenceMillis < DateUtils.HOUR_IN_MILLIS) {
                    long minutes = differenceMillis / DateUtils.MINUTE_IN_MILLIS;
                    return minutes + " min ago";
                } else {
                    return DateUtils.getRelativeTimeSpanString(timeInMillis, now, DateUtils.HOUR_IN_MILLIS).toString();
                }
            } catch (ParseException e) {
                e.printStackTrace();
                return inputDate;
            }
        }
    }
}
