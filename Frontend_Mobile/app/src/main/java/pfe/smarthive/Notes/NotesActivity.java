package pfe.smarthive.Notes;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Calendar.AgendaActivity;
import pfe.smarthive.MainActivity;
import pfe.smarthive.R;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import pfe.smarthive.model.Notes;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotesAdapter notesAdapter;
    Long rucheId;
    String ruchename;
    TextView title;
    private ImageView addNoteImageView, back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        rucheId = getIntent().getLongExtra("rrrId", -1);
        ruchename = getIntent().getStringExtra("rrrname");
        title = findViewById(R.id.title);
        title.setText(ruchename + " - Notes");
        recyclerView = findViewById(R.id.recrec);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesAdapter = new NotesAdapter(this);
        recyclerView.setAdapter(notesAdapter);

        back = findViewById(R.id.back_arrow3);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(NotesActivity.this, MainActivity.class));
                finish();
            }
        });

        addNoteImageView = findViewById(R.id.addNoteImageView);
        addNoteImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddNoteDialog();
            }
        });

        shownotes();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(NotesActivity.this, MainActivity.class));
        finish();
    }

    private void shownotes(){
        Service service = new Apis().getService();
        Call<List<Notes>> call = service.getNotesByRucheId(rucheId);
        call.enqueue(new Callback<List<Notes>>() {
            @Override
            public void onResponse(Call<List<Notes>> call, Response<List<Notes>> response) {
                if (response.isSuccessful()) {
                    List<Notes> notesList = response.body();
                    if (notesList != null) {
                        notesAdapter.setData(notesList);
                    }
                } else {
                    Log.e("NotesActivity", "Failed to fetch notes: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<Notes>> call, Throwable t) {
                Log.e("NotesActivity", "Error fetching notes: " + t.getMessage());
            }
        });
    }

    private void showAddNoteDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_note);
        EditText notedate = dialog.findViewById(R.id.notedate);
        EditText noteContent = dialog.findViewById(R.id.noteContent);
        TextView dialogTit = dialog.findViewById(R.id.dialogTit);
        Button closeButton = dialog.findViewById(R.id.Cancelbt);
        Button addNoteButton = dialog.findViewById(R.id.addNoteButton);

        dialogTit.setText(getString(R.string.AddNotes) + " " + ruchename);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String currentDateAndTime = sdf.format(new Date());

        notedate.setText(currentDateAndTime);
        notedate.setFocusable(false);
        notedate.setClickable(false);

        addNoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String date = notedate.getText().toString().trim();
                String content = noteContent.getText().toString().trim();

                if (!date.isEmpty() && !content.isEmpty()) {
                    addNote(date, content);
                    dialog.dismiss();
                }
            }
        });

        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void addNote(String date, String content) {
        Service service = new Apis().getService();
        Notes newNote = new Notes(date, content);
        Call<Notes> call = service.addNoteByRucheId(rucheId, newNote);
        call.enqueue(new Callback<Notes>() {
            @Override
            public void onResponse(Call<Notes> call, Response<Notes> response) {
                if (response.isSuccessful()) {
                    Notes addedNote = response.body();
                    if (addedNote != null) {
                        notesAdapter.addData(addedNote);
                        shownotes();
                    }
                } else {
                    Log.e("NotesActivity", "Failed to add note: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Notes> call, Throwable t) {
                Log.e("NotesActivity", "Error adding note: " + t.getMessage());
            }
        });
    }
}


