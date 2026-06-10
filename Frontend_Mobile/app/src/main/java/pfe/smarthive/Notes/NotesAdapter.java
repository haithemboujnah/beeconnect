package pfe.smarthive.Notes;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.R;
import pfe.smarthive.model.Notes;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NotesViewHolder> {

    private List<Notes> notesList;
    private Context context;

    public NotesAdapter(Context context) {
        this.notesList = new ArrayList<>();
        this.context = context;
    }

    public void setData(List<Notes> notesList) {
        this.notesList = notesList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notes, parent, false);
        return new NotesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotesViewHolder holder, int position) {
        Notes note = notesList.get(position);
        holder.bind(note);
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    public void addData(Notes note) {
        this.notesList.add(note);
        notifyItemInserted(notesList.size() - 1);
    }

    class NotesViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {

        private TextView noteobsTextView, notedateTextView;

        public NotesViewHolder(@NonNull View itemView) {
            super(itemView);
            noteobsTextView = itemView.findViewById(R.id.noteobsTextView);
            notedateTextView = itemView.findViewById(R.id.notedateTextView);

            itemView.setOnLongClickListener(this);
        }

        public void bind(Notes note) {
            String[] observationsLines = note.getObservations().split("\n");

            SpannableString formattedObservations = new SpannableString("");
            for (String line : observationsLines) {
                String formattedLine = "• " + line + "\n";
                SpannableString spannableLine = new SpannableString(formattedLine);

                int colonIndex = formattedLine.indexOf(":");
                if (colonIndex != -1) {
                    spannableLine.setSpan(new StyleSpan(Typeface.BOLD), 0, colonIndex + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    spannableLine.setSpan(new ForegroundColorSpan(Color.parseColor("#006400")), 0, colonIndex + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }

                formattedObservations = (SpannableString) SpannableString.valueOf(TextUtils.concat(formattedObservations, spannableLine));
            }

            noteobsTextView.setText(formattedObservations);
            notedateTextView.setText(note.getDate());
        }

        @Override
        public boolean onLongClick(View v) {
            showContext(notesList.get(getAdapterPosition()).getNoteid(), v);
            return true;
        }

        private void showContext(final long noteId, View anchorView) {
            View contextMenuView = LayoutInflater.from(context).inflate(R.layout.custom_menu_item2, null);
            final PopupWindow popupWindow = new PopupWindow(
                    contextMenuView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true
            );

            TextView deleteTextView = contextMenuView.findViewById(R.id.deleteTitle);
            ImageView deleteIcon = contextMenuView.findViewById(R.id.deleteIcon);
            TextView updateTextView = contextMenuView.findViewById(R.id.updateTitle);
            ImageView updateIcon = contextMenuView.findViewById(R.id.updateIcon);

            View.OnClickListener deleteClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDeleteConfirmationDialog(noteId);
                    popupWindow.dismiss();
                }
            };

            deleteTextView.setOnClickListener(deleteClickListener);
            deleteIcon.setOnClickListener(deleteClickListener);

            View.OnClickListener updateClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showUpdateDialog(noteId);
                    popupWindow.dismiss();
                }
            };

            updateTextView.setOnClickListener(updateClickListener);
            updateIcon.setOnClickListener(updateClickListener);

            popupWindow.showAsDropDown(anchorView, 0, -120);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (popupWindow.isShowing()) {
                        popupWindow.dismiss();
                    }
                }
            }, 3000);
        }

        private void showDeleteConfirmationDialog(final long noteId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_confirmation, null);
            builder.setView(dialogView);

            TextView titleTextView = dialogView.findViewById(R.id.dialogTitle);
            TextView messageTextView = dialogView.findViewById(R.id.dialogMessage);
            Button btnYes = dialogView.findViewById(R.id.btnYes);
            Button btnNo = dialogView.findViewById(R.id.btnNo);

            titleTextView.setText("Confirm Deletion");
            messageTextView.setText(context.getString(R.string.deleteask2) + " " + noteId + "?");

            final AlertDialog alertDialog = builder.create();

            btnYes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteNote(noteId);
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

        private void deleteNote(Long noteId) {
            Service service = new Apis().getService();
            Call<Void> call = service.deleteNote(noteId);
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(context, "Ruche deleted successfully", Toast.LENGTH_SHORT).show();
                        for (int i = 0; i < notesList.size(); i++) {
                            if (notesList.get(i).getNoteid().equals(noteId)) {
                                notesList.remove(i);
                                notifyItemRemoved(i);
                                break;
                            }
                        }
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


        private void showUpdateDialog(final long noteId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_update_note, null);
            builder.setView(dialogView);

            EditText editTextNoteContent = dialogView.findViewById(R.id.upContent);
            EditText editTextNotedate = dialogView.findViewById(R.id.upnotedate);
            Button btnUpdate = dialogView.findViewById(R.id.btnUpdate);
            Button btnCancel = dialogView.findViewById(R.id.Cancelbt);
            editTextNoteContent.setText(context.getString(R.string.UpdateNotes));

            Notes existingNote = null;
            for (Notes note : notesList) {
                if (note.getNoteid() == noteId) {
                    existingNote = note;
                    break;
                }
            }

            if (existingNote != null) {
                editTextNoteContent.setText(existingNote.getObservations());
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            String currentDateAndTime = sdf.format(new Date());

            editTextNotedate.setText(currentDateAndTime);
            editTextNotedate.setFocusable(false);
            editTextNotedate.setClickable(false);

            final AlertDialog alertDialog = builder.create();

            btnUpdate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String updatedContent = editTextNoteContent.getText().toString().trim();
                    String updatedDate = editTextNotedate.getText().toString().trim();
                    if (!updatedContent.isEmpty()) {
                        updateNote(noteId, updatedDate,updatedContent);
                        alertDialog.dismiss();
                    } else {
                        Toast.makeText(context, "Note content cannot be empty", Toast.LENGTH_SHORT).show();
                    }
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

        private void updateNote(final long noteId, String date, String content) {
            Service service = new Apis().getService();
            Notes updatedNote = new Notes(date, content);

            Call<Notes> call = service.updateNote(noteId, updatedNote);
            call.enqueue(new Callback<Notes>() {
                @Override
                public void onResponse(Call<Notes> call, Response<Notes> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(context, "Note updated successfully", Toast.LENGTH_SHORT).show();
                        for (int i = 0; i < notesList.size(); i++) {
                            if (notesList.get(i).getNoteid().equals(noteId)) {
                                notesList.set(i, response.body());
                                notifyItemChanged(i);
                                break;
                            }
                        }
                    } else {
                        Toast.makeText(context, "Failed to update note", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Notes> call, Throwable t) {
                    Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        }

    }
}
