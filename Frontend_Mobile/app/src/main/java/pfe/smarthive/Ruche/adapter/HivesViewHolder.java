package pfe.smarthive.Ruche.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.MainActivity;
import pfe.smarthive.Notes.NotesActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Ruche;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HivesViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {
    TextView t1, t2,t3,t4;
    private HivesAdapter adapter;
    private Context context;
    private List<Ruche> list;
    ImageView edit,eyeIcon,notes;
    MainActivity activity;
    public HivesViewHolder(@NonNull View itemView, List<Ruche> list, Context context,HivesAdapter adapter,MainActivity activity) {
        super(itemView);
        this.context = context;
        this.activity = activity;
        t1 = itemView.findViewById(R.id.hivesname);
        t2 = itemView.findViewById(R.id.hivesetat);
        t3 = itemView.findViewById(R.id.hivesdate);
        //t4 = itemView.findViewById(R.id.hivestype);
        eyeIcon = itemView.findViewById(R.id.eyeIcon);
        notes = itemView.findViewById(R.id.hiveIcon);
        this.list = list;
        this.adapter = adapter;


        eyeIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Long rucheId = list.get(getAdapterPosition()).getRucheId();
                String rucheName = list.get(getAdapterPosition()).getNom();

                SharedPreferences sharedPreferences = context.getSharedPreferences("infff", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.clear();
                editor.putLong("rucheId", rucheId);
                editor.putString("rucheName", rucheName);
                editor.apply();

                activity.startQRCodeScanning(rucheId,rucheName);
                Toast.makeText(context, "Scan your code to retrieve hive information.", Toast.LENGTH_SHORT).show();
            }
        });

        notes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, NotesActivity.class);
                i.putExtra("rrrId", list.get(getAdapterPosition()).getRucheId());
                i.putExtra("rrrname", list.get(getAdapterPosition()).getNom());
                context.startActivity(i);
            }
        });


        edit = itemView.findViewById(R.id.edit);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog(list.get(getAdapterPosition()).getRucheId());
            }
        });

        itemView.setOnLongClickListener(this);

    }

    @Override
    public boolean onLongClick(View v) {
        showContext(list.get(getAdapterPosition()).getRucheId());
        return true;
    }


    private void showContext(final long rucheId) {
        View contextMenuView = LayoutInflater.from(context).inflate(R.layout.custom_menu_item, null);
        final PopupWindow popupWindow = new PopupWindow(
                contextMenuView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        TextView deleteTextView = contextMenuView.findViewById(R.id.title);
        ImageView deleteIcon = contextMenuView.findViewById(R.id.icon);

        View.OnClickListener deleteClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmationDialog(rucheId);
                popupWindow.dismiss();
            }
        };
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                popupWindow.dismiss();
            }
        }, 3000);

        deleteTextView.setOnClickListener(deleteClickListener);
        deleteIcon.setOnClickListener(deleteClickListener);

        popupWindow.showAsDropDown(itemView, 740, -50);
    }

    private void showDeleteConfirmationDialog(final long rucheId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_confirmation, null);
        builder.setView(dialogView);

        TextView titleTextView = dialogView.findViewById(R.id.dialogTitle);
        TextView messageTextView = dialogView.findViewById(R.id.dialogMessage);
        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        titleTextView.setText("Confirm Deletion");
        messageTextView.setText(context.getString(R.string.deleteask) + " " + rucheId + "?");

        final AlertDialog alertDialog = builder.create();

        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteRuche(rucheId);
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




    public void bind(Ruche hive) {
        t1.setText(hive.getNom());
        t2.setText(hive.getEtat());
        t3.setText(context.getString(R.string.HiveDate) + ": " + hive.getDateinstalation());
        //t4.setText("Type: " + hive.getTyper());
        if ("Actif".equals(hive.getEtat()) || "Active".equals(hive.getEtat()) || "نشط".equals(hive.getEtat())) {
            t2.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.green));
        }  else {
            t2.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.yellow));
        }
    }


    private void deleteRuche(final long rucheId) {
        Service service = new Apis().getService();
        Call<Void> call = service.deleteRuche(rucheId);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Ruche deleted successfully", Toast.LENGTH_SHORT).show();
                    removeItem(rucheId);
                } else {
                    Toast.makeText(context, "Failed to delete ruche", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void removeItem(long rucheId) {
        int pos = -1;

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRucheId() == rucheId) {
                pos = i;
                break;
            }
        }
        if (pos != -1) {
            list.remove(pos);
            adapter.notifyItemRemoved(pos);
        }
    }

    private void showEditDialog(final long rucheId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_hive, null);
        final EditText HName = dialogView.findViewById(R.id.editTextHiveName);
        final EditText HDate = dialogView.findViewById(R.id.editTextHiveDate);


        final Spinner HEtat = dialogView.findViewById(R.id.editTextHiveEtat);
        HEtat.setPopupBackgroundResource(R.drawable.spinner_background);
        String[] etatOptions = {context.getString(R.string.active), context.getString(R.string.under_maintenance)};

        ArrayAdapter<String> etatAdapter = new ArrayAdapter<>(context, R.layout.custom_spinner_dropdown_item2, etatOptions);
        etatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        HEtat.setAdapter(etatAdapter);

        HName.setText(list.get(getAdapterPosition()).getNom());
        HDate.setText(list.get(getAdapterPosition()).getDateinstalation());
        HEtat.setSelection(Arrays.asList(etatOptions).indexOf(list.get(getAdapterPosition()).getEtat()));
        builder.setView(dialogView);

        Button btnOk = dialogView.findViewById(R.id.btnOk);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        final AlertDialog alertDialog = builder.create();

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = HName.getText().toString();
                String newDate = HDate.getText().toString();
                String newEtat = HEtat.getSelectedItem().toString();
                updateRucheName(rucheId, newName, newDate, newEtat);
                alertDialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        alertDialog.show();
    }


    private void updateRucheName(final long rucheId, final String newName,final String newDate,final String newEtat) {
        Service service = new Apis().getService();
        Call<Ruche> call = service.updateRuche(rucheId, new Ruche(newName,newDate,newEtat));
        call.enqueue(new Callback<Ruche>() {
            @Override
            public void onResponse(Call<Ruche> call, Response<Ruche> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Ruche updated successfully", Toast.LENGTH_SHORT).show();

                    list.get(getAdapterPosition()).setNom(newName);
                    list.get(getAdapterPosition()).setDateinstalation(newDate);
                    list.get(getAdapterPosition()).setEtat(newEtat);
                    adapter.notifyItemChanged(getAdapterPosition());
                } else {
                    Toast.makeText(context, "Failed to update ruche", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Ruche> call, Throwable t) {
                Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
