package br.ulbra.appsenhas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;



public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    private EditText editAppName, editLogin, editSenha;
    private Button btnSalvar, btnLogoff;
    private RecyclerView recyclerView;
    private List<AppSenha> listaSenhas;
    private SenhasAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
        editAppName = findViewById(R.id.editAppName);
        editLogin = findViewById(R.id.editLogin);
        editSenha = findViewById(R.id.editSenha);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnLogoff = findViewById(R.id.btnLogoff);
        recyclerView = findViewById(R.id.recyclerView);

        listaSenhas = new ArrayList<>();
        adapter = new SenhasAdapter(listaSenhas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnSalvar.setOnClickListener(v -> salvarSenha());
        btnLogoff.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        carregarSenhas();
    }

    private void salvarSenha() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Usuário não logado", Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = user.getUid();
        String appName = editAppName.getText().toString().trim();
        String login = editLogin.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        if (appName.isEmpty() || login.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference userRef = database.child("users").child(uid).child("apps").child(appName);
        HashMap<String, String> appData = new HashMap<>();
        appData.put("login", login);
        appData.put("senha", senha);

        userRef.setValue(appData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Senha salva!", Toast.LENGTH_SHORT).show();
                    editAppName.setText("");
                    editLogin.setText("");
                    editSenha.setText("");
                    carregarSenhas();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void carregarSenhas() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;
        String uid = user.getUid();
        DatabaseReference userRef = database.child("users").child(uid).child("apps");

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                listaSenhas.clear();
                for (DataSnapshot appSnapshot : snapshot.getChildren()) {
                    String appName = appSnapshot.getKey();
                    String login = appSnapshot.child("login").getValue(String.class);
                    String senha = appSnapshot.child("senha").getValue(String.class);
                    listaSenhas.add(new AppSenha(appName, login, senha));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "Erro: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}