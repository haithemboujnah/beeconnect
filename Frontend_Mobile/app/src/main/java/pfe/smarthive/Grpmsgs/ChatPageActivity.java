package pfe.smarthive.Grpmsgs;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.checkerframework.checker.units.qual.C;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.GestAnnActivity;
import pfe.smarthive.MainActivity;
import pfe.smarthive.R;
import pfe.smarthive.WelcomeActivity;
import pfe.smarthive.model.Apiculteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatPageActivity extends AppCompatActivity {

    private List<GpMessage> messages = new ArrayList<>();
    private GpMessageAdapter messageAdapter;
    private EditText editTextMessage;
    private long apiId;
    private long senderApiId;
    private String apiculteurUsername;
    ImageView back, mem,buttonChooseImage;
    DrawerLayout drawerLayout;
    private FirebaseFirestore db;
    private CollectionReference messagesCollection;
    private List<Apiculteur> groupMembers;
    private Uri mImageUri;
    DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("messages");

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
        setContentView(R.layout.activity_group_chat2);

        RecyclerView recyclerViewChat = findViewById(R.id.listViewChat);
        editTextMessage = findViewById(R.id.editTextMessage);
        ImageButton buttonSendMessage = findViewById(R.id.buttonSendMessage);
        back = findViewById(R.id.back_arrow6);
        mem = findViewById(R.id.mem);
        drawerLayout = findViewById(R.id.drawer_layout);

        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new GpMessageAdapter(this, messages);
        recyclerViewChat.setAdapter(messageAdapter);
        recyclerViewChat.scrollToPosition(messages.size() - 1);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiId = sharedPreferences.getLong("apiculteur_Id", 0);

        String apiculteurNom = sharedPreferences.getString("apiculteur_nom", "");
        String apiculteurPrenom = sharedPreferences.getString("apiculteur_prenom", "");
        apiculteurUsername = apiculteurNom + " " + apiculteurPrenom;

        loadMessages();


        buttonChooseImage = findViewById(R.id.button_choose_image);
        buttonChooseImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        buttonSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mImageUri != null) {
                    uploadImage();
                } else {
                    sendMessage();
                }
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ChatPageActivity.this, MainActivity.class));
                finish();
            }
        });

        mem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(Gravity.RIGHT);
                loadMembers();
            }
        });

        FirebaseApp.initializeApp(this);
        db = FirebaseFirestore.getInstance();

        if (db == null) {
            Log.e("GroupChatActivity2", "Firestore initialization failed");
        } else {
            messagesCollection = db.collection("messages");
        }

        Log.d("GroupChatActivity2", "Firebase initialized: " + (FirebaseApp.getApps(this).size() > 0));
        Log.d("GroupChatActivity2", "Firestore instance: " + (db != null));
        Log.d("GroupChatActivity2", "Messages collection: " + (messagesCollection != null));

        initFCM();
        setupDrawerLayout();
        loadMembers();
    }

    private void initFCM() {
        FirebaseMessaging.getInstance().subscribeToTopic("user_" + apiId)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("GroupChatActivity2", "Subscribed to FCM topic: user_" + apiId);
                    } else {
                        Log.e("GroupChatActivity2", "FCM subscription failed", task.getException());
                    }
                });
    }


    private void setupDrawerLayout() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                drawerLayout.closeDrawer(Gravity.RIGHT);
                return true;
            }
        });
    }

    private void loadMembers() {
        Service service = new Apis().getService();
        Call<List<Apiculteur>> call = service.getApiculteurs();
        call.enqueue(new Callback<List<Apiculteur>>() {
            @Override
            public void onResponse(Call<List<Apiculteur>> call, Response<List<Apiculteur>> response) {
                if (response.isSuccessful()) {
                    groupMembers = response.body();
                    updateNavigationView(groupMembers);
                } else {
                    Toast.makeText(ChatPageActivity.this, "Failed to fetch members", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Apiculteur>> call, Throwable t) {
                Toast.makeText(ChatPageActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateNavigationView(List<Apiculteur> apiculteurs) {
        NavigationView navigationView = findViewById(R.id.nav_view);
        Menu menu = navigationView.getMenu();
        menu.clear();

        for (Apiculteur apiculteur : apiculteurs) {
            MenuItem menuItem = menu.add(Menu.NONE, Menu.NONE, Menu.NONE, "");
            menuItem.setActionView(R.layout.menu_item_layout);
            View actionView = menuItem.getActionView();

            TextView textViewName = actionView.findViewById(R.id.menuItemText);
            TextView textViewId = actionView.findViewById(R.id.menuItemSubtitle);
            ImageView leave = findViewById(R.id.leave);
            String fullName = apiculteur.getNom() + " " + apiculteur.getPrenom();

            Paint paint = new Paint();
            paint.setTextSize(textViewName.getTextSize());
            int textWidth = (int) paint.measureText(fullName);

            int numTabs = 16;
            if (textWidth<200) { numTabs = 25;}
            else if (textWidth<300) { numTabs = 20;}

            StringBuilder tabs = new StringBuilder();
            for (int i = 0; i < numTabs; i++) {
                tabs.append("\t");
            }
            String formattedName = String.format("%s%s", fullName, tabs);

            textViewName.setText(formattedName);
            textViewId.setText("Member ID : " + apiculteur.getApiId());

            leave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Animation animFadeOut = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.fade_out);
                    animFadeOut.setAnimationListener(new Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(Animation animation) {}

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            leaveout();
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) {}
                    });

                    v.startAnimation(animFadeOut);
                }
            });
        }
    }

    private void leaveout(){
        Service service = new Apis().getService();
        Call<Apiculteur> call = service.deactivateApiculteur(apiId);

        call.enqueue(new Callback<Apiculteur>() {
            @Override
            public void onResponse(Call<Apiculteur> call, Response<Apiculteur> response) {
                if (response.isSuccessful()) {
                    SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("apiculteur_status", false);
                    editor.apply();
                    Intent i = new Intent(ChatPageActivity.this, MainActivity.class);
                    startActivity(i);
                    overridePendingTransition(R.anim.godown,R.anim.goup);
                    finish();
                    Toast.makeText(ChatPageActivity.this, "You have left the group chat.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ChatPageActivity.this, "Failed to join the group chat.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Apiculteur> call, Throwable t) {
                Toast.makeText(ChatPageActivity.this, "Failed to join the group chat.", Toast.LENGTH_SHORT).show();
                Log.e("GroupChatActivity", "Error joining group chat: " + t.getMessage());
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {

            mImageUri = data.getData();

            Glide.with(this).load(mImageUri).into(buttonChooseImage);

        }
    }

    private void uploadImage() {

        File imageFile = convertImageToFile(mImageUri);

        if (imageFile == null) {
            Toast.makeText(ChatPageActivity.this, "Failed to convert image", Toast.LENGTH_SHORT).show();
            return;
        }

        String image = imageFile.getName();
        if (!image.isEmpty()) {
        SimpleDateFormat sdf = new SimpleDateFormat("d MMM", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        GpMessage message = new GpMessage(apiId, apiculteurUsername, currentDate, false, image);

        messages.add(message);
        messageAdapter.notifyDataSetChanged();

        senderApiId = apiId;

        saveMessageToFirestore(message);

        sendFCMNotification(image);

        mImageUri = null;
        buttonChooseImage.setImageResource(R.drawable.image);
     }
    }


    private void sendMessage() {
        String messageText = editTextMessage.getText().toString().trim();
        if (!messageText.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("d MMM", Locale.getDefault());
            String currentDate = sdf.format(new Date());

            GpMessage message = new GpMessage(apiId, apiculteurUsername, messageText, currentDate, false);

            messages.add(message);
            messageAdapter.notifyDataSetChanged();

            senderApiId = apiId;

            saveMessageToFirestore(message);

            sendFCMNotification(messageText);
            editTextMessage.getText().clear();
        }
    }

    private void sendFCMNotification(String messageText) {
        for (Apiculteur member : groupMembers) {
            long recipientApiId = member.getApiId();
            if (recipientApiId == senderApiId) {
                Log.e("GroupChatActivity2", "This is the logged-in user, skipping notification.");
            } else {
                Log.d("NotificationDebug", "apiId: " + apiId + ", recipientApiId: " + recipientApiId);

                // if (apiId == recipientApiId) {
                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    NotificationChannel channel = new NotificationChannel("channel_id", "Channel Name", NotificationManager.IMPORTANCE_DEFAULT);
                    notificationManager.createNotificationChannel(channel);
                }

                NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "channel_id")
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle("New Message From " + apiculteurUsername +" to "+recipientApiId)
                        .setContentText(messageText)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT);

                notificationManager.notify((int) recipientApiId, builder.build());
            }
        }
    }

    private boolean is24HoursPassed(String lastDate, String currentDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("d MMM", Locale.getDefault());
        try {
            if (lastDate != null) {
                Date lastMsgDate = sdf.parse(lastDate);
                Date currentMsgDate = sdf.parse(currentDate);

                long diffInMillis = currentMsgDate.getTime() - lastMsgDate.getTime();
                long hoursPassed = diffInMillis / (60 * 60 * 1000);

                return hoursPassed >= 24;
            } else {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void saveMessageToFirestore(GpMessage message) {
        messagesCollection.add(message)
                .addOnSuccessListener(documentReference -> Log.d("GroupChatActivity2", "Message added with ID: " + documentReference.getId()))
                .addOnFailureListener(e -> Log.w("GroupChatActivity2", "Error adding message", e));
    }

    private void loadMessages() {
        if (messagesCollection != null) {
            messagesCollection.get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        messages.clear();

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            GpMessage message = document.toObject(GpMessage.class);
                            messages.add(message);
                        }

                        Collections.sort(messages, (message1, message2) ->
                                Long.compare(message1.getTimestamp(), message2.getTimestamp()));

                        updateDateHeaders();

                        messageAdapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        Log.e("GroupChatActivity2", "Error loading messages", e);
                        Toast.makeText(ChatPageActivity.this, "Error loading messages: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Log.e("GroupChatActivity2", "Firestore messagesCollection is null");
        }
    }


    private void updateDateHeaders() {
        String lastDate = null;

        for (GpMessage message : messages) {
            boolean isDateHeader = lastDate == null || is24HoursPassed(lastDate, message.getDate());
            message.setDateHeader(isDateHeader);
            lastDate = message.getDate();
        }
    }

    private File convertImageToFile(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] bytes = getBytes(inputStream);

            File tempFile = File.createTempFile("tempImage", null, getCacheDir());
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(bytes);
            fos.close();

            return tempFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(ChatPageActivity.this, MainActivity.class));
        finish();
    }
}
