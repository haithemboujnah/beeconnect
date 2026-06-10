package pfe.smarthive.Grpmsgs;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.RemoteMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import pfe.smarthive.Api.Apis;
import pfe.smarthive.Api.Service;
import pfe.smarthive.MainActivity;
import pfe.smarthive.R;
import pfe.smarthive.model.Apiculteur;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GroupChatActivity extends AppCompatActivity {

    private List<GpMessage> messages = new ArrayList<>();
    private long apiId;

    ImageView back;
    DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);

        back = findViewById(R.id.back_arrow6);
        drawerLayout = findViewById(R.id.drawer_layout);
        Button joinButton = findViewById(R.id.join_button);


        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
        apiId = sharedPreferences.getLong("apiculteur_Id", 0);

        boolean apiculteurStatus = sharedPreferences.getBoolean("apiculteur_status", false); // Retrieve status


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(GroupChatActivity.this, MainActivity.class));
                finish();
            }
        });


        if (apiculteurStatus) {
            Intent intent = new Intent(GroupChatActivity.this, ChatPageActivity.class);
            startActivity(intent);
            finish();
        } else {
            joinButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Service service = new Apis().getService();
                    Call<Apiculteur> call = service.activateApiculteur(apiId);

                    call.enqueue(new Callback<Apiculteur>() {
                        @Override
                        public void onResponse(Call<Apiculteur> call, Response<Apiculteur> response) {
                            if (response.isSuccessful()) {
                                SharedPreferences sharedPreferences = getSharedPreferences("MyPrefsFile", Context.MODE_PRIVATE);
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putBoolean("apiculteur_status", true);
                                editor.apply();
                                Intent intent = new Intent(GroupChatActivity.this, ChatPageActivity.class);
                                startActivity(intent);
                                overridePendingTransition(R.anim.goup,R.anim.godown);
                                finish();
                                Toast.makeText(GroupChatActivity.this, "You have joined the group chat.", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(GroupChatActivity.this, "Failed to join the group chat.", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Apiculteur> call, Throwable t) {
                            Toast.makeText(GroupChatActivity.this, "Failed to join the group chat.", Toast.LENGTH_SHORT).show();
                            Log.e("GroupChatActivity", "Error joining group chat: " + t.getMessage());
                        }
                    });
                }
            });
        }

    }

}
