package pfe.smarthive.Contactmsgs;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.messaging.FirebaseMessaging;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import pfe.smarthive.AnnActivity;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.Grpmsgs.GpMessage;
import pfe.smarthive.MainActivity2;
import pfe.smarthive.R;
import pfe.smarthive.model.Apiculteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContactActivity extends AppCompatActivity {

    private List<MsgContact> messages = new ArrayList<>();
    private MsgContactAdapter messageAdapter;
    private EditText editTextMessage;

    ImageView back, imgp,appel;
    TextView name;
    DrawerLayout drawerLayout;
    long xannonceurid;
    long annonceurid, ApiId, AgriId,idp,idx,apiculteurId,agriculteurId;
    String namet, nom, apiculteurNumero ;

    @Override
    protected void onStart() {
        super.onStart();
        if (messages.isEmpty()) {
            loadMessages();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_chat);

        RecyclerView recyclerViewChat = findViewById(R.id.listViewChat);
        editTextMessage = findViewById(R.id.editTextMessage);
        ImageButton buttonSendMessage = findViewById(R.id.buttonSendMessage);
        back = findViewById(R.id.back_arrow6);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        ApiId = sharedPreferences.getLong("apiculteur_Id", 0);
        String apiculteurNom = sharedPreferences.getString("apiculteur_nom", "");
        String apiculteurPrenom = sharedPreferences.getString("apiculteur_prenom", "");
        namet = apiculteurNom + " " + apiculteurPrenom;
         apiculteurNumero = sharedPreferences.getString("apiculteur_numero", "");
        AgriId = sharedPreferences.getLong("agriculteur_Id", 0);
        apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
        agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);

        annonceurid = getIntent().getLongExtra("id", 0);


        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new MsgContactAdapter(this, messages);
        recyclerViewChat.setAdapter(messageAdapter);
        recyclerViewChat.scrollToPosition(messages.size() - 1);

       /*
        sharedPreferences = getSharedPreferences("contctppl", Context.MODE_PRIVATE);
        xannonceurid = sharedPreferences.getLong("prio", 0);
        if (-1 != agriculteurId) {
            loadMessages();
            if (!messages.isEmpty()) {
                nom = sharedPreferences.getString("lastMessage", "");
                name = findViewById(R.id.name);
                name.setText(nom);
                imgp = findViewById(R.id.imgp);
                Drawable drawable = getNameDrawable((nom).charAt(0));
                imgp.setImageDrawable(drawable);

            } else {
                name = findViewById(R.id.name);
                name.setText("");
                Toast.makeText(this, "None contacted you", Toast.LENGTH_SHORT).show();
            }
        } else if (apiculteurId != -1){
            nom = getIntent().getStringExtra("name");
            name = findViewById(R.id.name);
            name.setText(nom);
            imgp = findViewById(R.id.imgp);
            Drawable drawable = getNameDrawable((nom).charAt(0));
            imgp.setImageDrawable(drawable);
        } else {
            name = findViewById(R.id.name);
            name.setText("");
            Toast.makeText(this, "None contacted you", Toast.LENGTH_SHORT).show();
        }*/

        appel= findViewById(R.id.appel);
        appel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (apiculteurId != -1) {
                    String phoneNumber = getIntent().getStringExtra("numero");
                    Toast.makeText(ContactActivity.this, ""+phoneNumber, Toast.LENGTH_SHORT).show();
                    if (!phoneNumber.isEmpty()) {
                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber)));
                    } else {
                        Toast.makeText(ContactActivity.this, "Phone number not available.", Toast.LENGTH_SHORT).show();
                    }
                } else if (agriculteurId != -1) {
                    SharedPreferences sharedPreferences = getSharedPreferences("contctppl", Context.MODE_PRIVATE);
                    String phoneNumber = sharedPreferences.getString("num", "");
                    if (!phoneNumber.isEmpty()) {
                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber)));
                    } else {
                        Toast.makeText(ContactActivity.this, "Phone number not available.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });


        drawerLayout = findViewById(R.id.drawer_layout);

        buttonSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendMessage();
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkonBackPressed(ContactActivity.this);
            }
        });
        loadMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
    }

    private void loadMessages() {
        Service service = new Apis().getService();

        if (apiculteurId != -1) {
            idx=apiculteurId;
        } else if (agriculteurId != -1) {
            idx=agriculteurId;
        }

        Call<List<MsgContact>> call = null;
        if (apiculteurId != -1) {
           call = service.getMessagesForUser2(idx,annonceurid);
        } else if (agriculteurId != -1) {
            call = service.getMessagesForUser(idx);
        }

        call.enqueue(new Callback<List<MsgContact>>() {
            @Override
            public void onResponse(Call<List<MsgContact>> call, Response<List<MsgContact>> response) {
                if (response.isSuccessful()) {
                    messages.clear();
                    messages.addAll(response.body());
                    messageAdapter.notifyDataSetChanged();
                    SharedPreferences sharedPreferences = getSharedPreferences("contctppl", Context.MODE_PRIVATE);
                    if (-1 != agriculteurId) {
                        if (!messages.isEmpty()) {
                            nom = sharedPreferences.getString("lastMessage", "");
                            name = findViewById(R.id.name);
                            name.setText(nom);
                            imgp = findViewById(R.id.imgp);
                            Drawable drawable = getNameDrawable((nom).charAt(0));
                            imgp.setImageDrawable(drawable);
                        } else {
                            name = findViewById(R.id.name);
                            name.setText("");
                            Toast.makeText(ContactActivity.this, "None contacted you", Toast.LENGTH_SHORT).show();
                        }
                    } else if (apiculteurId != -1) {
                        nom = getIntent().getStringExtra("name");
                        name = findViewById(R.id.name);
                        name.setText(nom);
                        imgp = findViewById(R.id.imgp);
                        Drawable drawable = getNameDrawable((nom).charAt(0));
                        imgp.setImageDrawable(drawable);
                    }
                } else {
                    Log.e("Load Messages", "Failed to load messages: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<MsgContact>> call, Throwable t) {
                Log.e("Load Messages", "Error loading messages: " + t.getMessage());
            }
        });
    }


    private void sendMessage() {
        SharedPreferences sharedPreferences = getSharedPreferences("contctppl", Context.MODE_PRIVATE);

        Service service = new Apis().getService();
        String messageText = editTextMessage.getText().toString().trim();
        MessageRequest messageRequest = null;
        MsgContact sentMessage = null;

        if (!messageText.isEmpty()) {
            if (apiculteurId != -1) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.clear();
                editor.putString("lastMessage", namet);
                editor.putString("num", apiculteurNumero);
                editor.putLong("lastMessageid", ApiId);
                editor.putLong("prio", annonceurid);
                editor.apply();
                messageRequest = new MessageRequest(ApiId, annonceurid, messageText);
                sentMessage = new MsgContact(apiculteurId, annonceurid, messageText);
            } else if (agriculteurId != -1) {
                long idp = sharedPreferences.getLong("lastMessageid", 0);
                messageRequest = new MessageRequest(AgriId, idp, messageText);
                sentMessage = new MsgContact(agriculteurId, annonceurid, messageText);
            }

            Call<Void> call = service.addMessage(messageRequest);
            MsgContact finalSentMessage = sentMessage;
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        messages.add(finalSentMessage);
                        messageAdapter.notifyDataSetChanged();
                        editTextMessage.setText("");
                    } else {
                        Log.e("Send Message", "Failed to send message: " + response.message());
                        Toast.makeText(ContactActivity.this, "Failed to send message", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e("Send Message", "Error sending message: " + t.getMessage());
                    Toast.makeText(ContactActivity.this, "Error sending message", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(ContactActivity.this, "Please enter a message", Toast.LENGTH_SHORT).show();
        }
    }


    private Drawable getNameDrawable(char firstChar) {
        int drawableResource;
        switch (firstChar % 8) {
            case 0:
                drawableResource = R.drawable.name_bg1;
                break;
            case 1:
                drawableResource = R.drawable.name_bg2;
                break;
            case 2:
                drawableResource = R.drawable.name_bg3;
                break;
            case 3:
                drawableResource = R.drawable.name_bg4;
                break;
            case 4:
                drawableResource = R.drawable.name_bg5;
                break;
            case 5:
                drawableResource = R.drawable.name_bg6;
                break;
            case 6:
                drawableResource = R.drawable.name_bg7;
                break;
            case 7:
                drawableResource = R.drawable.name_bg8;
                break;
            default:
                drawableResource = R.drawable.name_bg1;
                break;
        }
        Drawable background = ContextCompat.getDrawable(this, drawableResource);

        Bitmap bitmap = Bitmap.createBitmap(background.getIntrinsicWidth(), background.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        background.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        background.draw(canvas);

        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(100);
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(String.valueOf(firstChar), paint.getTextSize() - 36, paint.getTextSize() + 5, paint);

        return new BitmapDrawable(getResources(), bitmap);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        checkonBackPressed(this);
    }

    public static void checkonBackPressed(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        long apiculteurId = sharedPreferences.getLong("apiculteur_Id", -1);
        long agriculteurId = sharedPreferences.getLong("agriculteur_Id", -1);


                if (apiculteurId != -1) {
                    Intent intent = new Intent(context, AnnActivity.class);
                    context.startActivity(intent);
                    ((AppCompatActivity) context).finish();
                } else if (agriculteurId != -1) {
                    Intent intent = new Intent(context, MainActivity2.class);
                    context.startActivity(intent);
                    ((AppCompatActivity) context).finish();
                }
            }
}
